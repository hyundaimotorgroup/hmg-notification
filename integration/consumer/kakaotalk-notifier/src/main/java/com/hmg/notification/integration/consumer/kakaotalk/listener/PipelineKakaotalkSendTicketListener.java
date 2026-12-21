package com.hmg.notification.integration.consumer.kakaotalk.listener;

import com.hmg.notification.backends.pipeline.model.PipelineSendResultTicket;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.ticket.topic.PipelineSendResultTicketTopic;
import com.hmg.notification.base.domain.kakaotalk.pipeline.model.communication.PipelineKakaotalkSendRequestTicket;
import com.hmg.notification.integration.consumer.kakaotalk.service.KakaotalkNotifierService;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PipelineKakaotalkSendTicketListener {

  private final KakaotalkNotifierService kakaotalkNotifierService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  public PipelineKakaotalkSendTicketListener(
      @NonNull KakaotalkNotifierService kakaotalkNotifierService,
      @NonNull final KafkaTemplate<String, Object> kafkaTemplate) {
    this.kakaotalkNotifierService = kakaotalkNotifierService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic).KAKAOTALK_SEND_REQUEST_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic).KAKAOTALK_SEND_REQUEST_TOPIC.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.pipeline-request.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.pipeline-request.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenPipelineSendRequest(final List<PipelineKakaotalkSendRequestTicket> tickets) {
    log.info("Consumed pipeline kakaotalk send request ticket. PipelineKakaotalkSendRequestTickets={}", tickets);

    KakaotalkRecordStatusType status;
    UUID recordId = null;

    for (PipelineKakaotalkSendRequestTicket ticket : tickets) {
      try {
        var result = kakaotalkNotifierService.send(ticket);
        status = result.status();
        recordId = result.entryId();
      } catch (Exception e) {
        log.warn("Failed to send pipeline kakaotalk send request ticket. ticket: {}", ticket, e);
        status = KakaotalkRecordStatusType.REQUEST_FAILED;
      }

      publishSendResult(ticket.pipelineRecordId(), recordId, status);
    }
  }

  private void publishSendResult(final UUID pipelineRecordId, final UUID recordId, final KakaotalkRecordStatusType status) {
    final var payload = PipelineSendResultTicket.builder()
        .notificationType(NotificationType.KAKAOTALK)
        .pipelineRecordId(pipelineRecordId)
        .recordId(recordId)
        .status(status.name())
        .build();
    final var topic = PipelineSendResultTicketTopic.PIPELINE_SEND_RESULT_TOPIC.getTopic();

    var future = kafkaTemplate.send(topic, payload);

    future.thenAccept(result -> log.info("Published kafka message. Pipeline sendResult notificationType:{}, topic:{}, sent: {}"
            , NotificationType.KAKAOTALK, topic, result.getRecordMetadata()))
        .exceptionally(ex -> {
          log.error("Failed to publish Kafka message. Pipeline sendResult notificationType: {}, topic:{}", NotificationType.KAKAOTALK, topic, ex);
          return null;
        });
  }
}
