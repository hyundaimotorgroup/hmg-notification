package com.hmg.notification.base.domain.event;

import com.hmg.notification.base.common.dto.event.model.EventSendResult;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventSubscriptionProducer {

  private static final String TOPIC_PREFIX = "event_%s";

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public EventSubscriptionProducer(@Qualifier("eventSubscriptionTemplate") KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void send(final UUID productId, final EventSendResult result) {
    try {
      final var topic = String.format(TOPIC_PREFIX, productId.toString());

      kafkaTemplate.send(topic, result);
    } catch (Exception e) {
      log.error("Failed to enqueue the event subscription information to Kafka. productId={}; result={}"
          , productId, result, e);
    }
  }
}
