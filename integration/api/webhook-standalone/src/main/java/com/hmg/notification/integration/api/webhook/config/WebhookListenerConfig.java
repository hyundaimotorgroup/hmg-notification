package com.hmg.notification.integration.api.webhook.config;

import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.KafkaListenerErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class WebhookListenerConfig {

  private final KafkaTemplate<String, Object> kafkaTemplate;
  private static final String UNHANDLED_TOPIC_SUFFIX = "-unhandled";

  public WebhookListenerConfig(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  @Bean
  public KafkaListenerContainerFactory<?> batchListenerFactory(
      ConcurrentKafkaListenerContainerFactory<?, ?> factory) {
    factory.setCommonErrorHandler(defaultErrorHandler());
    return factory;
  }

  @Bean
  public KafkaListenerErrorHandler managementTicketErrorHandler() {
    return (message, exception) -> {
      log.error(
          "Error occurred while management ticket. payload={}",
          message.getPayload(),
          exception.getRootCause());
      return message;
    };
  }

  private DefaultErrorHandler defaultErrorHandler() {
    DeadLetterPublishingRecoverer deadLetterPublishingRecoverer =
        new DeadLetterPublishingRecoverer(
            kafkaTemplate, (consumerRecord, e) -> {
          log.error("Unhandled exception - consumerRecord={}", consumerRecord, e);
          return new TopicPartition(
              consumerRecord.topic() + UNHANDLED_TOPIC_SUFFIX,
              consumerRecord.partition());
        });
    deadLetterPublishingRecoverer.setExceptionHeadersCreator((kafkaHeaders, exception, isKey, headerNames) -> {
      var rootCause = ExceptionUtils.getRootCause(exception);
      log.error("Creating unhandled exception dead letter headers. e=", exception);
      kafkaHeaders.add(
          "exception-message",
          rootCause.getMessage().getBytes(StandardCharsets.UTF_8));
      kafkaHeaders.add(
          "exception-class",
          rootCause.getClass().toString().getBytes(StandardCharsets.UTF_8));
    });
    return new DefaultErrorHandler(deadLetterPublishingRecoverer, new FixedBackOff(0, 1));
  }
}
