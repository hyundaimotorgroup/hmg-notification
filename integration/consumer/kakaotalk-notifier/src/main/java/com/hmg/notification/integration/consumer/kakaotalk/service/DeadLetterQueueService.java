package com.hmg.notification.integration.consumer.kakaotalk.service;

import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.ProducerListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DeadLetterQueueService {

  private final KafkaTemplate<String, Object> kafkaTemplate;

  private ProducerListener<String, Object> producerListener() {
    return new ProducerListener<>() {
      @Override
      public void onSuccess(ProducerRecord<String, Object> producerRecord, RecordMetadata recordMetadata) {
          log.debug("Succeeded to enqueue into DLQ. topic={} key={}", producerRecord.topic(), producerRecord.key());
      }

      @Override
      public void onError(ProducerRecord<String, Object> producerRecord, RecordMetadata recordMetadata, Exception exception) {
        log.error("Failed to enqueue into DLQ. topic={} key={}", producerRecord.topic(), producerRecord.key());
        // NOTE file backup, ...
      }
    };
  }

  public DeadLetterQueueService(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
    this.kafkaTemplate.setProducerListener(producerListener());
  }

  public void enqueue(RecordEntryDLQTicket recordEntryDLQTicket) {
    log.debug("Enqueue into record entry DLQ. topic={}, key={}", recordEntryDLQTicket.getTopic(), recordEntryDLQTicket.getKey());
    kafkaTemplate.send(recordEntryDLQTicket.getTopic(), recordEntryDLQTicket.getKey(), recordEntryDLQTicket);
  }

  public void enqueue(RecordDLQTicket recordDLQTicket) {
    log.debug("Enqueue into record DLQ. topic={}, key={}", recordDLQTicket.getTopic(), recordDLQTicket.getKey());
    kafkaTemplate.send(recordDLQTicket.getTopic(), recordDLQTicket.getKey(), recordDLQTicket);
  }
}
