package com.hmg.notification.integration.consumer.email.service;

import com.hmg.notification.base.common.ticket.ScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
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

  public void enqueue(final RecordEntryScheduleTicket recordEntryScheduleTicket, final DlqStepType step) {
    log.debug("Enqueue into record entry schedule DLQ. topic={}, key={}", recordEntryScheduleTicket.getTopic(step), recordEntryScheduleTicket.getKey());
    kafkaTemplate.send(
        recordEntryScheduleTicket.getTopic(step),
        recordEntryScheduleTicket.getKey(),
        recordEntryScheduleTicket);
  }

  public void enqueue(final ScheduleTicket scheduleTicket, final DlqStepType step) {
    log.debug("Enqueue into record schedule DLQ. topic={}, key={}", scheduleTicket.getTopic(step), scheduleTicket.getKey());
    kafkaTemplate.send(
        scheduleTicket.getTopic(step),
        scheduleTicket.getKey(),
        scheduleTicket);
  }

  public void enqueue(final RecordEntryResendTicket recordEntryResendTicket, final DlqStepType step) {
    log.debug("Enqueue into record entry resend DLQ. topic={}, key={}", recordEntryResendTicket.getTopic(step), recordEntryResendTicket.getKey());
    kafkaTemplate.send(
        recordEntryResendTicket.getTopic(step),
        recordEntryResendTicket.getKey(),
        recordEntryResendTicket);
  }

  public void enqueue(final RecordResendTicket recordResendTicket, final DlqStepType step) {
    log.debug("Enqueue into record resend DLQ. topic={}, key={}", recordResendTicket.getTopic(step), recordResendTicket.getKey());
    kafkaTemplate.send(
        recordResendTicket.getTopic(step),
        recordResendTicket.getKey(),
        recordResendTicket);
  }

}
