package com.hmg.notification.integration.api.pipeline.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.pipeline.PipelineService;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStepResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PipelineException;
import com.hmg.notification.base.common.record.PipelineRecordSearchOptions;
import com.hmg.notification.base.common.utils.DateUtils;
import com.hmg.notification.base.domain.pipeline.record.model.InsertPipelineRecordDto;
import com.hmg.notification.base.domain.pipeline.record.model.InsertPipelineRecordStepDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDto;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntryPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordResponse.PipelineStepRecordCommunication;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSendReceiver;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecRequest;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecResponse;
import com.hmg.notification.integration.api.pipeline.model.dto.InsertPipelineSpecDto;
import com.hmg.notification.integration.api.pipeline.model.dto.UpdatePipelineSpecDto;
import com.hmg.notification.integration.api.pipeline.model.dto.UpsertPipelineStepDto;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class PipelineApiService {

  private final PipelineService service;
  private final AdminService adminService;

  public PipelineApiService(
      @NonNull final PipelineService service,
      @NonNull final AdminService adminService) {
    this.service = service;
    this.adminService = adminService;
  }

  public PipelineSpecResponse createSpec(
      final UUID productId,
      final PipelineSpecRequest pipelineSpecRequest) {
    final var steps = Streams.of(pipelineSpecRequest.steps())
        .map(step -> UpsertPipelineStepDto.of(productId, step))
        .toList();
    verifyStepApplicationOwnership(productId, steps);
    final var result = service.create(InsertPipelineSpecDto.builder()
        .productId(productId)
        .name(pipelineSpecRequest.name())
        .description(pipelineSpecRequest.description())
        .steps(steps)
        .build());

    return PipelineSpecResponse.of(result);
  }

  public PipelineSpecResponse updateSpec(
      final UUID productId,
      String pipelineId,
      final PipelineSpecRequest pipelineSpecRequest) {
    final var steps = Streams.of(pipelineSpecRequest.steps())
        .map(step -> UpsertPipelineStepDto.of(productId, step))
        .toList();
    verifyStepApplicationOwnership(productId, steps);
    final var result = service.update(UpdatePipelineSpecDto.builder()
        .productId(productId)
        .pipelineId(UUID.fromString(pipelineId))
        .name(pipelineSpecRequest.name())
        .description(pipelineSpecRequest.description())
        .steps(steps)
        .build());

    return PipelineSpecResponse.of(result);
  }

  private void verifyStepApplicationOwnership(final UUID productId, final List<UpsertPipelineStepDto> steps) {
    for (final var step : steps) {
      final UUID appProductId = switch (step.notificationType()) {
        case SMS -> adminService.getSmsApplication(step.applicationId()).productId();
        case KAKAOTALK -> adminService.getKakaotalkApplication(step.applicationId()).productId();
        default -> null;
      };
      if (appProductId != null && !productId.equals(appProductId)) {
        log.debug("Pipeline step applicationId does not belong to productId; applicationId={} productId={}",
            step.applicationId(), productId);
        throw PipelineException.of(
            "Step applicationId does not belong to productId; applicationId=" + step.applicationId(),
            ErrorType.PIPELINE_STEPS_CREATING_ERROR);
      }
    }
  }

  public void deleteSpec(final UUID productId, final String pipelineId) {
    service.delete(productId, UUID.fromString(pipelineId));
  }

  public PipelineSpecPageResponse getSpecMetaList(final UUID productId, final Integer page, final Integer size) {
    final var slice = service.getPipelineList(productId, page, size);

    return CommunicationUtils.toSpecPageResponse(slice.map(PipelineSpecResponse::of));
  }

  public PipelineSpecResponse getSpec(final UUID productId, final String pipelineId) {
    final var result = service.getPipeline(productId, UUID.fromString(pipelineId));

    return PipelineSpecResponse.of(result);
  }

  /*
   * Saves the pipeline record recipientNumber the database
   * Publishes the first step send request recipientNumber the message queue
   */
  public PipelineRecordDto send(final UUID productId,
      final UUID apiKey,
      final UUID pipelineId,
      final String billingKey,
      final PipelineSendReceiver receiver,
      final Map<String, String> parameters) {
    final var pipelineSpecResult = service.getPipeline(productId, pipelineId);
    final var pipelineSteps = pipelineSpecResult.steps();

    if (CollectionUtils.isEmpty(pipelineSteps)) {
      throw PipelineException.of(
          "Pipeline specification by pipelineId '" + pipelineId + "' steps not found",
          ErrorType.PIPELINE_SPEC_LOAD_ERROR);
    }

    adminService.validateBillingKey(productId, billingKey);

    final var pipelineRecordDto = createPipelineRecord(productId, apiKey, pipelineId, pipelineSpecResult.name(), billingKey, receiver, parameters, pipelineSteps);

    final var firstStep = pipelineSteps.get(0);
    PipelineRecordStatus status = null;

    try {
      var future = service.publishSendRequest(pipelineRecordDto.id(), productId, pipelineId, billingKey, receiver.phoneNumber(), parameters, firstStep);

      future.get();

      status = PipelineRecordStatus.IN_PROGRESS;
    } catch (Exception e) {
      log.error("Failed recipientNumber publish pipeline send request ticket. recordId({}),", pipelineRecordDto.id(), e);

      status = PipelineRecordStatus.FAILED;
    }

    service.updatePipelineRecordStatus(productId, pipelineRecordDto.id(), status);

    return PipelineRecordDto.builder()
        .id(pipelineRecordDto.id())
        .productId(productId)
        .pipelineId(pipelineId)
        .apiKeyId(apiKey)
        .receiverNumber(receiver.phoneNumber())
        .parameters(parameters)
        .pipelineRecordStatus(status)
        .build();
  }

  private PipelineRecordDto createPipelineRecord(final UUID productId,
      final UUID apiKey,
      final UUID pipelineId,
      final String pipelineName,
      final String billingKey,
      final PipelineSendReceiver receiver,
      final Map<String, String> parameters,
      final List<? extends PipelineStepResult> pipelineSteps) {
    final var pipelineRecordDto = service.createPipelineRecord(InsertPipelineRecordDto.builder()
        .productId(productId)
        .apiKeyId(apiKey)
        .pipelineId(pipelineId)
        .pipelineName(pipelineName)
        .billingKey(billingKey)
        .receiverNumber(receiver.phoneNumber())
        .parameters(parameters)
        .pipelineRecordStatus(PipelineRecordStatus.PENDING)
        .build());

    pipelineSteps.forEach(step ->
        service.createPipelineRecordStep(InsertPipelineRecordStepDto.builder()
            .pipelineRecordId(pipelineRecordDto.id())
            .productId(productId)
            .pipelineId(pipelineId)
            .billingKey(billingKey)
            .pipelineStepId(step.pipelineStepId())
            .notificationType(step.notificationType())
            .applicationId(step.applicationId())
            .templateId(step.templateId())
            .order(step.order())
            .pipelineStepStatus(PipelineRecordStepStatus.PENDING)
            .build()));

    return pipelineRecordDto;
  }

  public PipelineRecordResponse getRecord(final UUID productId,
      final UUID recordId) {
    final var pipelineRecordDetailDto = service.getPipelineRecordDetail(productId, recordId);

    if (Objects.isNull(pipelineRecordDetailDto)) {
      throw PipelineException.of(ErrorType.PIPELINE_RECORD_LOAD_ERROR.getMessage(), ErrorType.PIPELINE_RECORD_LOAD_ERROR);
    }

    return PipelineRecordResponse.builder()
        .recordId(Objects.toString(pipelineRecordDetailDto.id(), null))
        .pipelineId(Objects.toString(pipelineRecordDetailDto.pipelineId(), null))
        .pipelineName(pipelineRecordDetailDto.pipelineName())
        .billingKey(pipelineRecordDetailDto.billingKey())
        .receiver(PipelineSendReceiver.builder()
            .phoneNumber(pipelineRecordDetailDto.receiverNumber())
            .build())
        .status(pipelineRecordDetailDto.pipelineRecordStatus())
        .parameters(pipelineRecordDetailDto.parameters())
        .steps(pipelineRecordDetailDto.pipelineRecordStepList().stream().map(
            PipelineStepRecordCommunication::of
        ).toList())
        .createdAt(pipelineRecordDetailDto.createdAt())
        .createdBy(pipelineRecordDetailDto.createdBy())
        .build();
  }

  public PipelineRecordEntryPageResponse getRecordEntries(
      final UUID productId,
      final String from,
      final String to,
      final PipelineRecordStatus status,
      final UUID recordId,
      final UUID pipelineId,
      final String pipelineName,
      final String phoneNumber,
      final String billingKey,
      final int page,
      final int size) {
    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);

    final var searchOptions = PipelineRecordSearchOptions.builder()
        .from(dateRange.from())
        .to(dateRange.to())
        .status(status)
        .recordId(recordId)
        .pipelineId(pipelineId)
        .pipelineName(pipelineName)
        .phoneNumber(phoneNumber)
        .billingKey(billingKey)
        .page(page)
        .size(size)
        .build();

    final var slice = service.getPipelineRecordsPage(productId, searchOptions);

    return CommunicationUtils.toPageResponse(slice);
  }

}

