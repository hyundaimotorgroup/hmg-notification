package com.hmg.notification.integration.consumer.email.listener;

import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.email.record.EmailRecordPreEncryptedEntity;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.Headers;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.KafkaListenerErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.type.TypeFactory;

@Slf4j
@Configuration
public class EmailNotifierListenerConfig {

  private final KafkaTemplate<String, Object> kafkaTemplate;
  private static final String UNHANDLED_TOPIC_SUFFIX = "-unhandled";
  private static final JavaType RECORD_STEP2_TICKET_ENTITY_SNAPSHOT_TYPE =
      TypeFactory.createDefaultInstance().constructParametricType(EmailRecordStep2DLQTicket.class, EmailRecordPreEncryptedEntity.class);

  public EmailNotifierListenerConfig(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  @Primary
  @Bean(name = "batchListenerFactory")
  public KafkaListenerContainerFactory<?> batchListenerFactory(
      @Qualifier("kafkaListenerContainerFactory") ConcurrentKafkaListenerContainerFactory<?, ?> factory) {
    factory.setCommonErrorHandler(defaultErrorHandler());
    return factory;
  }

  @Bean(name = "singleListenerFactory")
  public KafkaListenerContainerFactory<?> singleListenerFactory(
      @Qualifier("kafkaListenerContainerFactory") ConcurrentKafkaListenerContainerFactory<?, ?> factory) {
    factory.setBatchListener(false);
    factory.setCommonErrorHandler(defaultErrorHandler());
    return factory;
  }

  @Bean(name = "singleDlqListenerFactory")
  public KafkaListenerContainerFactory<?> singleDlqListenerFactory(
      @Qualifier("kafkaListenerContainerFactory") ConcurrentKafkaListenerContainerFactory<?, ?> factory) {
    factory.setBatchListener(false);
    factory.setCommonErrorHandler(defaultErrorHandler());
    final var properties = factory.getContainerProperties();
    properties.setIdleBetweenPolls(5000L);
    return factory;
  }

  @Bean
  public KafkaListenerErrorHandler managementTicketErrorHandler() {
    return (message, exception) -> {
      log.error("Error occurred while management ticket. payload={}", message.getPayload(), exception.getRootCause());
      return message;
    };
  }

  private DefaultErrorHandler defaultErrorHandler() {
    DeadLetterPublishingRecoverer deadLetterPublishingRecoverer =
        new DeadLetterPublishingRecoverer(kafkaTemplate, (consumerRecord, e) -> {
          log.error("Unhandled exception - topic={} partition={} offset={}", consumerRecord.topic(), consumerRecord.partition(), consumerRecord.offset(), e);
          return new TopicPartition(consumerRecord.topic() + UNHANDLED_TOPIC_SUFFIX, consumerRecord.partition());
        });
    deadLetterPublishingRecoverer.setExceptionHeadersCreator((kafkaHeaders, exception, isKey, headerNames) -> {
      var rootCause = ExceptionUtils.getRootCause(exception);
      log.error("Creating unhandled exception dead letter headers. e=", exception);
      kafkaHeaders.add("exception-message", rootCause.getMessage().getBytes(StandardCharsets.UTF_8));
      kafkaHeaders.add("exception-class", rootCause.getClass().toString().getBytes(StandardCharsets.UTF_8));
    });
    return new DefaultErrorHandler(deadLetterPublishingRecoverer, new FixedBackOff(0, 1));
  }

  public static JavaType determineGenericType(String topic, byte[] data, Headers headers) {
    if (topic.equals(RecordTicketTopic.EMAIL_RECORD.getStep2DLQTopic())) {
      return RECORD_STEP2_TICKET_ENTITY_SNAPSHOT_TYPE;
    }
    return null;
  }
}
