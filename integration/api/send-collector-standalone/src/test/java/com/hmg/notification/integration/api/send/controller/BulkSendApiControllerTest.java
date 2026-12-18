package com.hmg.notification.integration.api.send.controller;

import static com.hmg.notification.base.web.auth.config.HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER;
import static com.hmg.notification.base.web.auth.config.HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordEntryMetadata;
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
import com.hmg.notification.integration.api.send.model.auth.CachedApiKey;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecipientGroupResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendResponse;
import com.hmg.notification.integration.api.send.model.communication.ErrorResponse;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRecipientGroupRequest;
import com.hmg.notification.integration.api.send.service.BulkSendApiService;
import com.hmg.notification.integration.api.send.service.RecipientApiService;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.StreamSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.core.publisher.Flux;

@Slf4j
@Import(TestcontainersConfig.class)
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles(profiles = "test")
public class BulkSendApiControllerTest extends AbstractIntegrationTest {

  @Autowired
  private BulkSendApiService bulkSendApiService;

  @Autowired
  private RecipientApiService recipientApiService;

  @Autowired
  private RedisTemplate<String, String> redisTemplate;

  @Autowired
  private KafkaConsumer<String, String> kafkaConsumer;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private MockMvc mockMvc;

  private static final UUID TEST_API_KEY = UUID.randomUUID();
  private static final UUID TEST_PRODUCT_ID = UUID.randomUUID();
  private static final UUID TEST_APPLICATION_ID = UUID.randomUUID();
  private static final CachedApiKey TEST_CACHED_API_KEY =
      new CachedApiKey(TEST_API_KEY, TEST_PRODUCT_ID, TEST_APPLICATION_ID, true, null, null, null, null);
  private static final RequestBinding TEST_REQUEST_BINDING = RequestBoundForApi.builder()
      .productId(TEST_PRODUCT_ID)
      .applicationId(TEST_APPLICATION_ID)
      .build();
  private static final UUID TEST_TEMPLATE_ID = UUID.randomUUID();
  private static final UUID TEST_GROUP_ID = UUID.randomUUID();
  private static final String TEST_BILLING_KEY = "test-billing-key";

  private static void authHeaders(HttpHeaders httpHeaders) {
    httpHeaders.add(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString());
    httpHeaders.add(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString());
  }


  private ConsumerRecords<String, String> pollMessages(String topic) {
    kafkaConsumer.subscribe(Collections.singletonList(topic));
    return kafkaConsumer.poll(Duration.ofSeconds(5));
  }

  private static long countMessagesByRecordId(ConsumerRecords<String, String> consumerRecords, UUID recordId) {
    return StreamSupport.stream(consumerRecords.spliterator(), false)
        .filter(record -> record.key().contains(recordId.toString()))
        .count();
  }

  @BeforeEach
  void setUp() throws JacksonException {
    var emailRecordEntryMetadata = new EmailRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, null, TEST_TEMPLATE_ID, null, null, null, null,
        null);
    redisTemplate.opsForValue().set(emailRecordEntryMetadata.getTemplateOriginalKey(), "cached email template");
    redisTemplate.opsForValue().set("auth:" + TEST_API_KEY, objectMapper.writeValueAsString(TEST_CACHED_API_KEY));

    var smsRecordEntryMetadata = new SmsRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, null, TEST_TEMPLATE_ID, null, null, null, null,
        null, null);
    redisTemplate.opsForValue().set(smsRecordEntryMetadata.getTemplateOriginalKey(), "cached sms template");
  }

  @AfterEach
  void tearDown() {
    redisTemplate.delete(redisTemplate.keys("*"));
  }

  @Test
  @DisplayName("Email Initial Send, without closedAt(default); Success")
  public void email_initial_send_without_closedAt_success() throws Exception {
    // given
    var tomorrow = ZonedDateTime.now().plusDays(1);
    var numReceiver = 2L;
    var request = TestDtoFactory.createEmailInitialRequest(TEST_TEMPLATE_ID, null, null, null, numReceiver);

    // when
    MvcResult mvcResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    mockMvc.perform(asyncDispatch(mvcResult))
        // then
        .andExpect(status().is2xxSuccessful())
        .andDo(result -> {
          BulkSendResponse<BulkSendEmailRecordResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(),
              objectMapper.getTypeFactory().constructParametricType(BulkSendResponse.class, BulkSendEmailRecordResponse.class));
          // verify api response
          assertThat(response).isNotNull();
          assertThat(response.accepted()).isEqualTo(numReceiver);
          assertThat(response.recordId()).isNotNull();

          // verify redis
          var emailRecordEntryMetadata = new EmailRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, response.recordId(), TEST_TEMPLATE_ID,
              null, null, null, null, null);
          assertThat(redisTemplate.opsForValue().get(emailRecordEntryMetadata.getTemplateSnapshotKey())).isEqualTo("cached email template");

          var cachedSubmitClosedAtValue = redisTemplate.opsForValue().get(emailRecordEntryMetadata.getSubmitClosedAtKey());
          assertThat(cachedSubmitClosedAtValue).isNotNull();
          assertThat(ZonedDateTime.parse(cachedSubmitClosedAtValue)).isAfterOrEqualTo(tomorrow);

          var cachedRequestClosedAtValue = redisTemplate.opsForValue().get(emailRecordEntryMetadata.getRequestClosedAtKey());
          assertThat(cachedRequestClosedAtValue).isNotNull();
          assertThat(ZonedDateTime.parse(cachedRequestClosedAtValue)).isAfterOrEqualTo(tomorrow);

          var cachedRecordKeys = redisTemplate.keys(emailRecordEntryMetadata.getRecordsKeyPattern());
          assertThat(cachedRecordKeys).size().isEqualTo(numReceiver);

          // verify kafka
          var emailRecordTicketCount = countMessagesByRecordId(
              pollMessages(RecordTicketTopic.EMAIL_RECORD.getTopic()),
              response.recordId());
          assertThat(emailRecordTicketCount).isEqualTo(numReceiver);

          var emailRecordEntryMessages = countMessagesByRecordId(
              pollMessages(RecordEntryTicketTopic.EMAIL_RECORD_ENTRY.getTopic()),
              response.recordId());
          assertThat(emailRecordEntryMessages).isEqualTo(1);
        });
  }

  @Test
  @DisplayName("Email Initial Send, with closedAt; Success")
  public void email_initial_send_with_closedAt_success() throws Exception {
    // given
    var numReceiver = 2L;
    var nextWeek = ZonedDateTime.now().plusDays(7);
    var request = TestDtoFactory.createEmailInitialRequest(TEST_TEMPLATE_ID, nextWeek, nextWeek, null, numReceiver);

    // when
    MvcResult mvcResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    mockMvc.perform(asyncDispatch(mvcResult))
        // then
        .andExpect(status().is2xxSuccessful())
        .andDo(result -> {
          BulkSendResponse<BulkSendEmailRecordResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(),
              objectMapper.getTypeFactory().constructParametricType(BulkSendResponse.class, BulkSendEmailRecordResponse.class));
          // verify api response
          assertThat(response).isNotNull();
          assertThat(response.accepted()).isEqualTo(numReceiver);
          assertThat(response.recordId()).isNotNull();

          // verify redis
          var emailRecordEntryMetadata = new EmailRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, response.recordId(), TEST_TEMPLATE_ID,
              null, null, null, null, null);
          assertThat(redisTemplate.opsForValue().get(emailRecordEntryMetadata.getTemplateSnapshotKey())).isEqualTo("cached email template");

          var cachedSubmitClosedAtValue = redisTemplate.opsForValue().get(emailRecordEntryMetadata.getSubmitClosedAtKey());
          assertThat(cachedSubmitClosedAtValue).isNotNull();
          assertThat(ZonedDateTime.parse(cachedSubmitClosedAtValue)).isEqualTo(nextWeek);

          var cachedRequestClosedAtValue = redisTemplate.opsForValue().get(emailRecordEntryMetadata.getRequestClosedAtKey());
          assertThat(cachedRequestClosedAtValue).isNotNull();
          assertThat(ZonedDateTime.parse(cachedRequestClosedAtValue)).isEqualTo(nextWeek);

          var cachedRecordKeys = redisTemplate.keys(emailRecordEntryMetadata.getRecordsKeyPattern());
          assertThat(cachedRecordKeys).size().isEqualTo(numReceiver);

          // verify kafka
          var emailRecordTicketCount = countMessagesByRecordId(
              pollMessages(RecordTicketTopic.EMAIL_RECORD.getTopic()),
              response.recordId());
          assertThat(emailRecordTicketCount).isEqualTo(numReceiver);

          var emailRecordEntryMessages = countMessagesByRecordId(
              pollMessages(RecordEntryTicketTopic.EMAIL_RECORD_ENTRY.getTopic()),
              response.recordId());
          assertThat(emailRecordEntryMessages).isEqualTo(1);
        });
  }


  @Test
  @DisplayName("Email Initial Send, unknown templateId; Failure")
  public void email_initial_send_unknown_templateId_failure() throws Exception {
    // given
    var templateId = UUID.randomUUID();
    var numReceiver = 2L;
    var nextWeek = ZonedDateTime.now().plusDays(7);
    var request = TestDtoFactory.createEmailInitialRequest(templateId, nextWeek, nextWeek, null, numReceiver);

    // when
    MvcResult mvcResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    mockMvc.perform(asyncDispatch(mvcResult))
        // then
        .andExpect(status().is4xxClientError())
        .andDo(result -> {
          var response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
          // verify api response
          assertThat(response).isNotNull();
          assertThat(response.resultCode()).isEqualTo(ErrorType.TEMPLATE_CACHE_NOT_FOUND_ERROR.getResponseCode());
          assertThat(response.description()).isEqualTo(ErrorType.TEMPLATE_CACHE_NOT_FOUND_ERROR.getMessage());
        });
  }

  @Test
  @DisplayName("Email Continuous Send; Success")
  public void email_continuous_send_success() throws Exception {
    // given
    MvcResult initialResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(TestDtoFactory.createEmailInitialRequest(TEST_TEMPLATE_ID, null, null, null, 0)))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    var initialResponse = objectMapper.readValue(
        mockMvc.perform(asyncDispatch(initialResult))
            .andReturn()
            .getResponse()
            .getContentAsString(),
        BulkSendResponse.class);
    var recordId = initialResponse.recordId();

    var numReceiver = 4L;
    var request = TestDtoFactory.createEmailContinuousRequest(recordId, numReceiver);

    // when
    MvcResult mvcResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    mockMvc.perform(asyncDispatch(mvcResult))
        // then
        .andExpect(status().is2xxSuccessful())
        .andDo(result -> {
          BulkSendResponse<BulkSendEmailRecordResponse> response = objectMapper.readValue(result.getResponse().getContentAsString(),
              objectMapper.getTypeFactory().constructParametricType(BulkSendResponse.class, BulkSendEmailRecordResponse.class));
          // verify api response
          assertThat(response).isNotNull();
          assertThat(response.accepted()).isEqualTo(numReceiver);
          assertThat(response.recordId()).isNotNull();

          // verify redis
          var emailRecordEntryMetadata = new EmailRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, response.recordId(), TEST_TEMPLATE_ID,
              null, null, null, null, null);

          var cachedRecordKeys = redisTemplate.keys(emailRecordEntryMetadata.getRecordsKeyPattern());
          assertThat(cachedRecordKeys).size().isEqualTo(numReceiver);

          // verify kafka
          var emailRecordTicketCount = countMessagesByRecordId(
              pollMessages(RecordTicketTopic.EMAIL_RECORD.getTopic()),
              response.recordId());
          assertThat(emailRecordTicketCount).isEqualTo(numReceiver);

          var emailRecordEntryMessages = countMessagesByRecordId(
              pollMessages(RecordEntryTicketTopic.EMAIL_RECORD_ENTRY.getTopic()),
              response.recordId());
          assertThat(emailRecordEntryMessages).isEqualTo(1);
        });
  }

  @Test
  @DisplayName("Email Continuous Send, after request closed; Failure")
  public void email_continuous_send_after_request_closed_failure() throws Exception {
    // given
    ZonedDateTime yesterday = ZonedDateTime.now().minusDays(1);
    MvcResult initialResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(TestDtoFactory.createEmailInitialRequest(TEST_TEMPLATE_ID, yesterday, yesterday, null, 0)))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    var initialResponse = objectMapper.readValue(
        mockMvc.perform(asyncDispatch(initialResult))
            .andReturn()
            .getResponse()
            .getContentAsString(),
        BulkSendResponse.class);
    var recordId = initialResponse.recordId();

    var numReceiver = 4L;
    var request = TestDtoFactory.createEmailContinuousRequest(recordId, numReceiver);

    // when
    MvcResult mvcResult = mockMvc.perform(post("/api/v1/bulk-send/email")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request))
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(request().asyncStarted())
        .andReturn();

    mockMvc.perform(asyncDispatch(mvcResult))
        // then
        .andExpect(status().is4xxClientError())
        .andDo(result -> {
          var response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
          // verify api response
          assertThat(response).isNotNull();
          assertThat(response.resultCode()).isEqualTo(ErrorType.BULK_REQUEST_CLOSED_ERROR.getResponseCode());
          assertThat(response.description()).isEqualTo(ErrorType.BULK_REQUEST_CLOSED_ERROR.getMessage());
        });
  }

  @Nested
  @DisplayName("Bulk send by recipient group")
  class BulkSendByRecipientGroup {

    @Test
    @DisplayName("SMS Send By Recipient Group; Success")
    public void sms_send_by_recipient_group_success() throws Exception {
      // given
      var nextWeek = ZonedDateTime.now().plusDays(7);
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
      var request = TestDtoFactory.createSendSmsRecipientGroupRequest(TEST_TEMPLATE_ID, recipientGroupSummary.groupId(), TEST_BILLING_KEY, nextWeek,
          nextWeek,
          nextWeek.plusDays(1));

      // when
      MvcResult mvcResult = mockMvc.perform(post("/api/v1/sms/bulk-send/recipient-group")
              .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
              .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(request))
              .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
          .andExpect(request().asyncStarted())
          .andReturn();

      mockMvc.perform(asyncDispatch(mvcResult))
          // then
          .andExpect(status().isOk())
          .andDo(result -> {
            var response = objectMapper.readValue(result.getResponse().getContentAsString(), BulkSendRecipientGroupResponse.class);
            UUID recordId = response.recordId();
            // verify kafka
            var smsGroupSendMessages = countMessagesByRecordId(
                pollMessages(RecipientGroupSendTicketTopic.SMS_RECIPIENT_GROUP_SEND.getTopic()),
                recordId);
            assertThat(smsGroupSendMessages).isEqualTo(1);

            var scheduleMessages = countMessagesByRecordId(
                pollMessages(RecordEntryTicketTopic.SMS_RECORD_ENTRY_SCHEDULE.getTopic()),
                recordId);
            assertThat(scheduleMessages).isEqualTo(1);

            // verify redis
            var smsRecordEntryMetadata = new SmsRecordEntryMetadata(TEST_PRODUCT_ID, TEST_APPLICATION_ID, recordId, TEST_TEMPLATE_ID, null, null,
                null, null, null, null);
            assertThat(redisTemplate.opsForValue().get(smsRecordEntryMetadata.getTemplateSnapshotKey())).isEqualTo("cached sms template");

            var cachedSubmitClosedAtValue = redisTemplate.opsForValue().get(smsRecordEntryMetadata.getSubmitClosedAtKey());
            assertThat(cachedSubmitClosedAtValue).isNotNull();
            assertThat(ZonedDateTime.parse(cachedSubmitClosedAtValue)).isAfterOrEqualTo(nextWeek);

            var cachedRequestClosedAtValue = redisTemplate.opsForValue().get(smsRecordEntryMetadata.getRequestClosedAtKey());
            assertThat(cachedRequestClosedAtValue).isNotNull();
            assertThat(ZonedDateTime.parse(cachedRequestClosedAtValue)).isAfterOrEqualTo(nextWeek);
          });
    }

    @Test
    @DisplayName("SMS Send By Recipient Group; already requested by other send")
    public void sms_send_by_recipient_group_already_requested_by_other_send() throws Exception {
      // given
      var nextWeek = ZonedDateTime.now().plusDays(7);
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
      var event = new BulkSendSmsRecipientGroupRequest(
          TEST_TEMPLATE_ID.toString(),
          recipientGroupSummary.groupId().toString(), null, null, null, null)
          .toEvent(TEST_PRODUCT_ID, TEST_APPLICATION_ID, UUID.randomUUID(), ZonedDateTime.now());

      var occupiedRecordEntryId = bulkSendApiService.recipientGroupSend(event).block();

      var request = TestDtoFactory.createSendSmsRecipientGroupRequest(TEST_TEMPLATE_ID, recipientGroupSummary.groupId(), TEST_BILLING_KEY, nextWeek,
          nextWeek,
          nextWeek.plusDays(1));

      // when
      MvcResult mvcResult = mockMvc.perform(post("/api/v1/sms/bulk-send/recipient-group")
              .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
              .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(request))
              .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
          .andExpect(request().asyncStarted())
          .andReturn();

      mockMvc.perform(asyncDispatch(mvcResult))
          // then
          .andExpect(status().is(ErrorType.BULK_RECIPIENT_GROUP_ALREADY_LOCKED.getHttpStatus().value()))
          .andDo(result -> {
            var response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
            Integer resultCode = response.resultCode();
            assertThat(resultCode).isEqualTo(ErrorType.BULK_RECIPIENT_GROUP_ALREADY_LOCKED.getResponseCode());

            // verify redis
            var lockValue = redisTemplate.opsForValue().get("recipient:sms:" + recipientGroupSummary.groupId() + ":lock");
            try {
              var lock = objectMapper.readValue(lockValue, ExcelReceiverBatch.Lock.class);
              assertThat(lock.productId()).isEqualTo(TEST_PRODUCT_ID);
              assertThat(lock.applicationId()).isEqualTo(TEST_APPLICATION_ID);
              assertThat(lock.recordEntryId()).isEqualTo(occupiedRecordEntryId);
            } catch (JacksonException e) {
              throw new RuntimeException(e);
            }
          });
    }

    @Test
    @DisplayName("SMS Send By Recipient Group; past scheduledAt")
    public void sms_send_by_recipient_group_past_scheduledAt() throws Exception {
      // given
      var nextWeek = ZonedDateTime.now().plusDays(7);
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
      var request = TestDtoFactory.createSendSmsRecipientGroupRequest(TEST_TEMPLATE_ID, recipientGroupSummary.groupId(), TEST_BILLING_KEY, nextWeek,
          nextWeek,
          ZonedDateTime.now().minusDays(1));

      // when
      MvcResult mvcResult = mockMvc.perform(post("/api/v1/sms/bulk-send/recipient-group")
              .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
              .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(request))
              .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
          // then
          .andExpect(status().is(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR.getHttpStatus().value()))
          .andDo(result -> {
            var response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
            Integer resultCode = response.resultCode();
            assertThat(resultCode).isEqualTo(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR.getResponseCode());
          })
          .andExpect(request().asyncNotStarted())
          .andReturn();
    }

    @Test
    @DisplayName("SMS Send By Recipient Group; Some chunk already expired")
    public void sms_send_by_recipient_group_chunk_expired() throws Exception {
      // given
      var nextWeek = ZonedDateTime.now().plusDays(7);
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
      var request = TestDtoFactory.createSendSmsRecipientGroupRequest(TEST_TEMPLATE_ID, recipientGroupSummary.groupId(), TEST_BILLING_KEY, nextWeek,
          nextWeek,
          nextWeek.plusDays(1));

      // assume a chunk expired already
      redisTemplate.delete(ExcelReceiverBatch.getChunkKey(recipientGroupSummary.groupId(), ExcelReceiverType.SMS.getKeyName(), 0));

      // when
      MvcResult mvcResult = mockMvc.perform(post("/api/v1/sms/bulk-send/recipient-group")
              .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
              .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(request))
              .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
          .andExpect(request().asyncStarted())
          .andReturn();

      mockMvc.perform(asyncDispatch(mvcResult))
          // then
          .andExpect(status().is(ErrorType.BULK_RECIPIENT_GROUP_EXPIRED.getHttpStatus().value()))
          .andDo(result -> {
            var response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
            Integer resultCode = response.resultCode();
            assertThat(resultCode).isEqualTo(ErrorType.BULK_RECIPIENT_GROUP_EXPIRED.getResponseCode());

            // verify redis
            var recipientGroupKeys = redisTemplate.keys("recipient:sms:" + recipientGroupSummary.groupId() + "*");
            assertThat(recipientGroupKeys).isEmpty();
          });
    }


  }
}