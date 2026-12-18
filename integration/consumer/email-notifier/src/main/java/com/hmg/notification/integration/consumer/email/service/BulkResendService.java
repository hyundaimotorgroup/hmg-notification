package com.hmg.notification.integration.consumer.email.service;

import com.hmg.notification.base.common.ticket.ticket.RecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.ProducerListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BulkResendService {

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public BulkResendService(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
    this.kafkaTemplate.setProducerListener(producerListener());
  }

  private ProducerListener<String, Object> producerListener() {
    return new ProducerListener<String, Object>() {
      @Override
      public void onSuccess(ProducerRecord<String, Object> producerRecord,
          RecordMetadata recordMetadata) {
        log.debug("Succeeded to enqueue into resend topic. topic={} key={}", producerRecord.topic(), producerRecord.key());
      }

      @Override
      public void onError(ProducerRecord<String, Object> producerRecord,
          RecordMetadata recordMetadata, Exception exception) {
        log.error("Failed to enqueue into resend topic. topic={} key={}", producerRecord.topic(), producerRecord.key(), exception);
      }
    };
  }

  public void enqueue(RecordResendTicket recordResendTicket, DlqStepType step) {
    log.debug("Enqueue into record resend topic. topic={} key={}", recordResendTicket.getTopic(step), recordResendTicket.getKey());
    kafkaTemplate.send(recordResendTicket.getTopic(step), recordResendTicket.getKey(), recordResendTicket);
  }

}
