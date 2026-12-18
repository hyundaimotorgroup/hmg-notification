package com.hmg.notification.backends.pipeline;

import com.hmg.notification.backends.pipeline.model.PipelineSendResultTicket;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.pipeline.model.record.InsertPipelineRecord;
import com.hmg.notification.base.common.dto.pipeline.model.record.InsertPipelineRecordStep;
import com.hmg.notification.base.common.dto.pipeline.model.spec.InsertPipelineSpec;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineSpecResult;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStep;
import com.hmg.notification.base.common.dto.pipeline.model.spec.UpdatePipelineSpec;
import com.hmg.notification.base.common.record.PipelineRecordSearchOptions;
import com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic;
import com.hmg.notification.base.common.ticket.topic.PipelineSendResultTicketTopic;
import com.hmg.notification.base.domain.kakaotalk.pipeline.model.communication.PipelineKakaotalkSendRequestTicket;
import com.hmg.notification.base.domain.pipeline.record.PipelineRecordService;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDetailDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordEntryDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordStepDto;
import com.hmg.notification.base.domain.pipeline.spec.PipelineSpecService;
import com.hmg.notification.base.domain.sms.pipeline.model.communication.PipelineSmsSendRequestTicket;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class PipelineService {

  private final PipelineSpecService specService;
  private final PipelineRecordService pipelineRecordService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  @Transactional
  public PipelineSpecResult create(final InsertPipelineSpec spec) {
    final var meta = specService.insertMeta(
        spec.productId(),
        spec.name(),
        spec.description(),
        (long) spec.steps().size());
    final var steps = specService.overwriteSteps(spec.productId(), meta.pipelineId(), spec.steps());

    return meta.toSpec(steps);
  }

  @Transactional
  public PipelineSpecResult update(final UpdatePipelineSpec spec) {
    final var meta = specService.updateMeta(
        spec.productId(),
        spec.pipelineId(),
        spec.name(),
        spec.description(),
        (long) spec.steps().size());
    final var steps = specService.overwriteSteps(spec.productId(), meta.pipelineId(), spec.steps());

    return meta.toSpec(steps);
  }

  public void delete(final UUID productId, final UUID pipelineId) {
    specService.markAsDisabled(productId, pipelineId);
  }

  // NOTE: Not sure about showing template and application details on this method
  public PipelineSpecResult getPipeline(UUID productId, UUID pipelineId) {
    return specService.findById(productId, pipelineId);
  }

  @Transactional(readOnly = true)
  public Slice<? extends PipelineSpecResult> getPipelineList(UUID productId, final Integer page, final Integer size) {
    final var pageable = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));

    return specService.findAllByProductId(productId, pageable);
  }

  @Transactional
  public PipelineRecordDto createPipelineRecord(final InsertPipelineRecord insertPipelineRecord) {
    return pipelineRecordService.createPipelineRecord(insertPipelineRecord);
  }

  @Transactional
  public void createPipelineRecordStep(final InsertPipelineRecordStep insertPipelineRecordStep) {
    pipelineRecordService.createPipelineRecordStep(insertPipelineRecordStep);
  }

  @Transactional
  public void updatePipelineRecordStatus(final UUID productId, final UUID pipelineRecordId, final PipelineRecordStatus pipelineStatus) {
    pipelineRecordService.updatePipelineRecordStatus(productId, pipelineRecordId, pipelineStatus);
  }

  @Transactional(readOnly = true)
  public PipelineRecordDetailDto getPipelineRecordDetail(UUID productId, UUID pipelineRecordId) {
    return pipelineRecordService.getPipelineRecordWithSteps(productId, pipelineRecordId);
  }

  @Transactional(readOnly = true)
  public Slice<PipelineRecordEntryDto> getPipelineRecordsPage(
      final UUID productId,
      final PipelineRecordSearchOptions searchOptions) {
    return pipelineRecordService.getPipelineRecordsPage(productId, searchOptions);
  }

  public CompletableFuture<SendResult<String, Object>> publishSendRequest(
      final UUID pipelineRecordId,
      final UUID productId,
      final UUID pipelineId,
      final String billingKey,
      final String phoneNumber,
      final Map<String, String> parameters,
      final PipelineStep pipelineStep) {
    final var firstStepKafkaTopic = getSendRequestKafkaTopic(pipelineStep.notificationType()).getTopic();

    final var sendRequestTicket = switch (pipelineStep.notificationType()) {
      case SMS -> PipelineSmsSendRequestTicket.builder()
          .pipelineRecordId(pipelineRecordId)
          .productId(productId)
          .pipelineId(pipelineId)
          .applicationId(pipelineStep.applicationId())
          .templateId(pipelineStep.templateId())
          .billingKey(billingKey)
          .receiverNumber(phoneNumber)
          .parameters(parameters)
          .sectors(PredefinedSector.PRIVILEGED_SECTORS)
          .build();
      case KAKAOTALK -> PipelineKakaotalkSendRequestTicket.builder()
          .pipelineRecordId(pipelineRecordId)
          .productId(productId)
          .pipelineId(pipelineId)
          .applicationId(pipelineStep.applicationId())
          .templateId(pipelineStep.templateId())
          .billingKey(billingKey)
          .receiverNumber(phoneNumber)
          .parameters(parameters)
          .sectors(PredefinedSector.PRIVILEGED_SECTORS)
          .build();
      case PUSH, EMAIL, WHATSAPP, RCS -> null;
    };

    log.info("Publish send request topic: {}, pipelineRecordId: {}", firstStepKafkaTopic, pipelineRecordId);

    return kafkaTemplate.send(firstStepKafkaTopic, sendRequestTicket);
  }

  public void publishSendResult(
      final NotificationType notificationType,
      final UUID recordId,
      final String status) {
    final var kafkaTopic = PipelineSendResultTicketTopic.PIPELINE_SEND_RESULT_TOPIC.getTopic();

    final var payload = PipelineSendResultTicket.builder()
        .notificationType(notificationType)
        .recordId(recordId)
        .status(status)
        .build();

    var future = kafkaTemplate.send(kafkaTopic, payload);

    future.thenAccept(result -> log.info("Published kafka message. Pipeline sendResult notificationType:{}, topic:{}, sent: {}"
            , notificationType, kafkaTopic, result.getRecordMetadata()))
        .exceptionally(ex -> {
          log.error("Failed to publish Kafka message. Pipeline sendResult notificationType: {}, topic:{}", notificationType, kafkaTopic, ex);
          return null;
        });
  }

  private PipelineSendRequestTicketTopic getSendRequestKafkaTopic(final NotificationType notificationType) {
    return switch (notificationType) {
      case PUSH -> PipelineSendRequestTicketTopic.PUSH_SEND_REQUEST_TOPIC;
      case SMS -> PipelineSendRequestTicketTopic.SMS_SEND_REQUEST_TOPIC;
      case KAKAOTALK -> PipelineSendRequestTicketTopic.KAKAOTALK_SEND_REQUEST_TOPIC;
      case EMAIL -> PipelineSendRequestTicketTopic.EMAIL_SEND_REQUEST_TOPIC;
      case WHATSAPP -> PipelineSendRequestTicketTopic.WHATSAPP_SEND_REQUEST_TOPIC;
      case RCS -> throw new UnsupportedOperationException();
    };
  }

  public PipelineRecordStepDto getPipelineRecordStepResult(final NotificationType notificationType, final UUID pipelineRecordId, final UUID notificationRecordId) {
    return pipelineRecordService.getPipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId);
  }

  @Transactional
  public int updatePipelineRecordStepResult(final NotificationType notificationType, final UUID pipelineRecordId, final UUID notificationRecordId, final String status) {
    return pipelineRecordService.updatePipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId, status);
  }
}
