package com.hmg.notification.integration.api.send.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import tools.jackson.core.JacksonException;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.domain.send.excel.SmsReceiver;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.base.web.auth.model.RequestBoundForApi;
import com.hmg.notification.integration.api.send.config.AbstractIntegrationTest;
import com.hmg.notification.integration.api.send.config.TestcontainersConfig;
import com.hmg.notification.integration.api.send.service.RecipientApiService;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.StreamSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Flux;

@Slf4j
@Import(TestcontainersConfig.class)
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@ActiveProfiles(profiles = "test")
public class BulkSendTicketListenerTest extends AbstractIntegrationTest {

  @Autowired
  private BulkSendApiController bulkSendApiController;

  @Autowired
  private RecipientApiService recipientApiService;

  @Autowired
  private RedisTemplate<String, String> redisTemplate;

  @Autowired
  private DefaultKafkaConsumerFactory<String, String> kafkaConsumerFactory;

  private static final UUID TEST_API_KEY = UUID.randomUUID();
  private static final UUID TEST_PRODUCT_ID = UUID.randomUUID();
  private static final UUID TEST_APPLICATION_ID = UUID.randomUUID();
  private static final UUID TEST_TEMPLATE_ID = UUID.randomUUID();
  private static final String TEST_BILLING_KEY = "test-billing-key";
  private static final RequestBinding TEST_REQUEST_BINDING =
      RequestBoundForApi.builder()
          .productId(TEST_PRODUCT_ID)
          .applicationId(TEST_APPLICATION_ID)
          .build();

  private ConsumerRecords<String, String> pollMessages(String topic) {
    try (var kafkaConsumer = kafkaConsumerFactory.createConsumer(UUID.randomUUID().toString(), Long.toString(System.currentTimeMillis()))) {
      kafkaConsumer.subscribe(Collections.singletonList(topic));
      return kafkaConsumer.poll(Duration.ofSeconds(5));
    }
  }

  private static long countMessagesByRecordId(ConsumerRecords<String, String> consumerRecords, UUID recordId) {
    return StreamSupport.stream(consumerRecords.spliterator(), false)
        .filter(record -> record.key().contains(recordId.toString()))
        .count();
  }

  @BeforeEach
  void setUp() {

    var smsRecordEntryMetadata = new SmsRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, null, TEST_TEMPLATE_ID, null, null, null, null,
        null, null);
    redisTemplate.opsForValue().set(smsRecordEntryMetadata.getTemplateOriginalKey(), "cached sms template");
  }

  @AfterEach
  void tearDown() {
    redisTemplate.delete(redisTemplate.keys("*"));
  }

  @Nested
  @DisplayName("Bulk send listener(SMS)")
  class SmsRecipientGroupSendListenerTest {

    private UUID setupRecipientGroup() {
      var parameterKeys = List.of("key1", "key2");
      var recipientGroupSummary = recipientApiService.createRecipientGroup(new ExcelReceiverBatch(
              Flux.fromIterable(List.of(
                  new SmsReceiver("01011111111", Map.of("key1", "val1")),
                  new SmsReceiver("01011111111", Map.of("key1", "val1", "key2", "val2"))
              )),
              ExcelReceiverType.SMS,
              new AtomicReference<>(parameterKeys),
              2))
          .block();
      return recipientGroupSummary.groupId();
    }

    private UUID setupRecipientGroupSendTicket(UUID groupId) {
      var nextWeek = ZonedDateTime.now().plusDays(7);
      var request = TestDtoFactory.createSendSmsRecipientGroupRequest(TEST_TEMPLATE_ID, groupId, TEST_BILLING_KEY, nextWeek,
          nextWeek,
          nextWeek.plusDays(1));

      var sendResponse = bulkSendApiController.sendSmsByRecipientGroup(TEST_REQUEST_BINDING, request)
          .getBody()
          .block();

      return sendResponse.recordId();
    }


    @Test
    @DisplayName("Process recipient group ticket; Success")
    public void sms_send_by_recipient_group_success() throws JacksonException {
      // given
      var groupId = setupRecipientGroup();
      var recordEntryId = setupRecipientGroupSendTicket(groupId);

      // when
      // then
      // Verify that the recipient group send ticket has produced
      var recipientGroupSendTickets = pollMessages(RecipientGroupSendTicketTopic.SMS_RECIPIENT_GROUP_SEND.getTopic());
      assertThat(countMessagesByRecordId(recipientGroupSendTickets, recordEntryId)).isEqualTo(1);

      // Wait for the listener to process the recipient group send ticket
      await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
        // Verify that record entry tickets are produced
        var recordEntryTickets = pollMessages(RecordEntryTicketTopic.SMS_RECORD_ENTRY.getTopic());
        assertThat(countMessagesByRecordId(recordEntryTickets, recordEntryId)).isEqualTo(1);

        // Verify that record tickets are produced
        var recordTickets = pollMessages(RecordTicketTopic.SMS_RECORD.getTopic());
        assertThat(countMessagesByRecordId(recordTickets, recordEntryId)).isEqualTo(2);

        // Verify metadata is cached
        var smsRecordEntryMetadata = new SmsRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, recordEntryId, TEST_TEMPLATE_ID, null, null,
            null, null,
            null, null);
        var cachedTemplate = redisTemplate.opsForValue().get(smsRecordEntryMetadata.getTemplateOriginalKey());
        assertThat(cachedTemplate).isNotNull();
        assertThat(cachedTemplate).isEqualTo("cached sms template");

        // Verify recipient group cache is evicted, except lock
        var recipientGroupKeys = redisTemplate.keys("recipient:sms:" + groupId + ":*");
        assertThat(recipientGroupKeys).containsOnly("recipient:sms:" + groupId + ":lock");
      });
    }
  }
}