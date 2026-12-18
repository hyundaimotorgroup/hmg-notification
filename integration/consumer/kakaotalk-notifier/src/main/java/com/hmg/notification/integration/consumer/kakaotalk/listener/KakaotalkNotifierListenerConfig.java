package com.hmg.notification.integration.consumer.kakaotalk.listener;

import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.Headers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
public class KakaotalkNotifierListenerConfig {

  private final KafkaTemplate<String, Object> kafkaTemplate;
  private static final String UNHANDLED_TOPIC_SUFFIX = "-unhandled";
  private static final JavaType RECORD_STEP2_TICKET_ENTITY_SNAPSHOT_TYPE =
      TypeFactory.createDefaultInstance().constructParametricType(KakaotalkRecordStep2DLQTicket.class, KakaotalkRecordPreEncryptedEntity.class);

  public KakaotalkNotifierListenerConfig(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  @Bean
  public KafkaListenerContainerFactory<?> batchListenerFactory(ConcurrentKafkaListenerContainerFactory<?, ?> factory) {
    factory.setCommonErrorHandler(defaultErrorHandler());
    return factory;
  }

  @Bean
  public KafkaListenerErrorHandler managementTicketErrorHandler() {
    return (message, exception) -> {
      log.error("Error occurred while management ticket, payload={}", message.getPayload(), exception.getRootCause());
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
      kafkaHeaders.add("exception-message", rootCause.getMessage().getBytes(StandardCharsets.UTF_8));
      kafkaHeaders.add("exception-class", rootCause.getClass().toString().getBytes(StandardCharsets.UTF_8));
    });
    return new DefaultErrorHandler(deadLetterPublishingRecoverer, new FixedBackOff(0, 1));
  }

  public static JavaType determineGenericType(String topic, byte[] data, Headers headers) {
    if (topic.equals(RecordTicketTopic.KAKAOTALK_RECORD.getStep2DLQTopic())) {
      return RECORD_STEP2_TICKET_ENTITY_SNAPSHOT_TYPE;
    }
    return null;
  }
}
