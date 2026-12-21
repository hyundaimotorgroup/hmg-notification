package com.hmg.notification.integration.consumer.sms.listener;

import com.hmg.notification.backends.pipeline.model.PipelineSendResultTicket;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.ticket.topic.PipelineSendResultTicketTopic;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.domain.sms.pipeline.model.communication.PipelineSmsSendRequestTicket;
import com.hmg.notification.integration.consumer.sms.service.SmsNotifierService;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PipelineSmsSendTicketListener {

  private final SmsNotifierService smsNotifierService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  public PipelineSmsSendTicketListener(
      @NonNull SmsNotifierService smsNotifierService,
      @NonNull final KafkaTemplate<String, Object> kafkaTemplate) {
    this.smsNotifierService = smsNotifierService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic).SMS_SEND_REQUEST_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic).SMS_SEND_REQUEST_TOPIC.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.pipeline-request.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.pipeline-request.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenPipelineSendRequest(final List<PipelineSmsSendRequestTicket> tickets) {
    log.info("Consumed pipeline sms send request ticket. PipelineSmsSendRequestTickets={}", tickets);

    SmsRecordStatusType status;
    UUID recordId = null;

    for (PipelineSmsSendRequestTicket ticket : tickets) {
      try {
        var result = smsNotifierService.send(ticket);
        recordId = result.entryId();
        status = result.status();
      } catch (Exception e) {
        log.warn("Failed to send pipeline sms send request ticket. ticket: {}", ticket, e);
        status = SmsRecordStatusType.REQUEST_FAILED;
      }

      publishSendResult(ticket.pipelineRecordId(), recordId, status);
    }
  }

  private void publishSendResult(final UUID pipelineRecordId, final UUID recordId, final SmsRecordStatusType status) {
    final var payload = PipelineSendResultTicket.builder()
        .notificationType(NotificationType.SMS)
        .pipelineRecordId(pipelineRecordId)
        .recordId(recordId)
        .status(status.name())
        .build();
    final var topic = PipelineSendResultTicketTopic.PIPELINE_SEND_RESULT_TOPIC.getTopic();

    var future = kafkaTemplate.send(topic, payload);

    future.thenAccept(result -> log.info("Published kafka message. Pipeline sendResult notificationType:{}, topic:{}, sent: {}"
            , NotificationType.SMS, topic, result.getRecordMetadata()))
        .exceptionally(ex -> {
          log.error("Failed to publish Kafka message. Pipeline sendResult notificationType: {}, topic:{}", NotificationType.SMS, topic, ex);
          return null;
        });
  }
}
