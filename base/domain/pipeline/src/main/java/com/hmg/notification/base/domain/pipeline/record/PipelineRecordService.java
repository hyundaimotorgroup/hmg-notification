package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.common.dto.pipeline.model.record.InsertPipelineRecord;
import com.hmg.notification.base.common.dto.pipeline.model.record.InsertPipelineRecordStep;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PipelineException;
import com.hmg.notification.base.common.record.PipelineRecordSearchOptions;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordStepEntity;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDetailDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordEntryDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordStepDto;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class PipelineRecordService {

  private final PipelineRecordRepository pipelineRecordRepository;
  private final PipelineRecordStepRepository pipelineRecordStepRepository;

  public PipelineRecordDto createPipelineRecord(final InsertPipelineRecord insertPipelineRecord) {
    final var insertedEntity = pipelineRecordRepository.save(PipelineRecordEntity.of(
        insertPipelineRecord.productId(),
        insertPipelineRecord.apiKeyId(),
        insertPipelineRecord.pipelineId(),
        insertPipelineRecord.pipelineName(),
        insertPipelineRecord.billingKey(),
        insertPipelineRecord.receiverNumber(),
        ObjectMapperUtils.serializedToString(insertPipelineRecord.parameters()),
        insertPipelineRecord.pipelineRecordStatus()
    ));

    return PipelineRecordDto.builder()
        .id(insertedEntity.getId())
        .productId(insertedEntity.getProductId())
        .apiKeyId(insertedEntity.getApiKeyId())
        .pipelineId(insertedEntity.getPipelineId())
        .billingKey(insertedEntity.getBillingKey())
        .receiverNumber(insertedEntity.getReceiverNumber())
        .pipelineRecordStatus(PipelineRecordStatus.valueOf(insertedEntity.getPipelineStatus()))
        .receiverNumber(insertedEntity.getReceiverNumber())
        .parameters(insertPipelineRecord.parameters())
        .build();
  }

  public PipelineRecordDetailDto getPipelineRecordWithSteps(final UUID productId, final UUID pipelineRecordId) {
    final var pipelineRecordEntity = pipelineRecordRepository.findByIdAndProductId(pipelineRecordId, productId);
    final var pipelineRecordStepEntities = pipelineRecordStepRepository.findByPipelineRecordId(pipelineRecordId);

    if (Objects.isNull(pipelineRecordEntity)) {
      throw PipelineException.of(ErrorType.PIPELINE_RECORD_LOAD_ERROR.getMessage(), ErrorType.PIPELINE_RECORD_LOAD_ERROR);
    }

    var pipelineRecordSteps = pipelineRecordStepEntities.stream().map(PipelineRecordService::toStepDto).toList();

    return PipelineRecordDetailDto.builder()
        .id(pipelineRecordEntity.getId())
        .productId(pipelineRecordEntity.getProductId())
        .apiKeyId(pipelineRecordEntity.getApiKeyId())
        .pipelineId(pipelineRecordEntity.getPipelineId())
        .pipelineName(pipelineRecordEntity.getPipelineName())
        .billingKey(pipelineRecordEntity.getBillingKey())
        .receiverNumber(pipelineRecordEntity.getReceiverNumber())
        .pipelineRecordStatus(PipelineRecordStatus.valueOf(pipelineRecordEntity.getPipelineStatus()))
        .receiverNumber(pipelineRecordEntity.getReceiverNumber())
        .parameters(ObjectMapperUtils.deserialize(ObjectMapperUtils.MAP_STRING_STRING, pipelineRecordEntity.getParameters()))
        .pipelineRecordStepList(pipelineRecordSteps)
        .createdAt(pipelineRecordEntity.getCreatedAt())
        .createdBy(pipelineRecordEntity.getCreatedBy())
        .build();
  }

  public void createPipelineRecordStep(final InsertPipelineRecordStep insertPipelineRecordStep) {
    pipelineRecordStepRepository.save(PipelineRecordStepEntity.of(
        insertPipelineRecordStep.pipelineRecordId(),
        insertPipelineRecordStep.productId(),
        insertPipelineRecordStep.pipelineId(),
        insertPipelineRecordStep.pipelineStepId(),
        insertPipelineRecordStep.notificationRecordId(),
        insertPipelineRecordStep.notificationType(),
        insertPipelineRecordStep.applicationId(),
        insertPipelineRecordStep.templateId(),
        insertPipelineRecordStep.order(),
        insertPipelineRecordStep.pipelineStepStatus()
    ));
  }

  public void updatePipelineRecordStatus(final UUID productId, final UUID pipelineRecordId, final PipelineRecordStatus pipelineStatus) {
    var pipelineRecordEntity = pipelineRecordRepository.findByIdAndProductId(pipelineRecordId, productId);
    pipelineRecordEntity.setPipelineStatus(pipelineStatus.toString());

    pipelineRecordRepository.save(pipelineRecordEntity);
  }

  public PipelineRecordStepDto getPipelineRecordStepResult(final NotificationType notificationType,
      final UUID pipelineRecordId,
      final UUID notificationRecordId) {
    PipelineRecordStepEntity pipelineRecordStepEntity;

    if (Objects.nonNull(pipelineRecordId)) {
      pipelineRecordStepEntity = pipelineRecordStepRepository.findByPipelineRecordIdAndNotificationType(pipelineRecordId, notificationType.name());
    } else {
      pipelineRecordStepEntity = pipelineRecordStepRepository.findByNotificationRecordIdAndNotificationType(notificationRecordId, notificationType.name());
    }

    return PipelineRecordStepDto.builder()
        .id(pipelineRecordStepEntity.getId())
        .productId(pipelineRecordStepEntity.getProductId())
        .pipelineId(pipelineRecordStepEntity.getPipelineId())
        .pipelineRecordId(pipelineRecordStepEntity.getPipelineRecordId())
        .pipelineStepId(pipelineRecordStepEntity.getPipelineStepId())
        .notificationRecordId(pipelineRecordStepEntity.getNotificationRecordId())
        .notificationType(notificationType)
        .applicationId(pipelineRecordStepEntity.getApplicationId())
        .templateId(pipelineRecordStepEntity.getTemplateId())
        .order(pipelineRecordStepEntity.getOrder())
        .pipelineStepStatus(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity.getPipelineStepStatus()))
        .build();
  }

  public Slice<PipelineRecordEntryDto> getPipelineRecordsPage(
      final UUID productId,
      final PipelineRecordSearchOptions searchOptions) {
    final var specs = SpecBuilder.builder(PipelineRecordEntity.class)
        .and(PipelineRecordSpecs.equalProductId(productId))
        .between(searchOptions.from(), searchOptions.to(), PipelineRecordSpecs::betweenCreatedAt)
        .ifNonNull(searchOptions.status(), PipelineRecordSpecs::equalStatus)
        .ifNonNull(searchOptions.recordId(), PipelineRecordSpecs::equalRecordId)
        .ifNonNull(searchOptions.pipelineId(), PipelineRecordSpecs::equalPipelineId)
        .ifNonNull(searchOptions.pipelineName(), PipelineRecordSpecs::equalPipelineName)
        .ifNonNull(searchOptions.phoneNumber(), PipelineRecordSpecs::equalsReceiverNumber)
        .ifNonNull(searchOptions.billingKey(), PipelineRecordSpecs::equalBillingKey)
        .build();
    final var pageable = PageRequest.of(searchOptions.page(), searchOptions.size(), Sort.by(Sort.Order.desc("createdAt")));

    final var slice = pipelineRecordRepository.findSliceAll(specs, pageable);

    if (slice.isEmpty()) {
      return slice.map(entity -> toEntryDto(entity, List.of()));
    }

    final var recordIds = slice.getContent().stream()
        .map(PipelineRecordEntity::getId)
        .toList();

    final Map<UUID, List<PipelineRecordStepDto>> stepsByRecordId = pipelineRecordStepRepository
        .findByPipelineRecordIdIn(recordIds)
        .stream()
        .map(PipelineRecordService::toStepDto)
        .collect(Collectors.groupingBy(PipelineRecordStepDto::pipelineRecordId));

    return slice.map(entity ->
        toEntryDto(entity, stepsByRecordId.getOrDefault(entity.getId(), List.of())));
  }

  public int updatePipelineRecordStepResult(final NotificationType notificationType, final UUID pipelineRecordId, final UUID notificationRecordId, final String status) {
    if (StringUtils.equals(PipelineRecordStepStatus.PENDING.name(), status)) {
      return 0;
    }

    var beforeStatus = PipelineRecordStepStatus.valueOf(status).getBeforeStatus();

    if (pipelineRecordId == null) {
      return pipelineRecordStepRepository.updateStepStatusByNotificationRecordId(notificationType.name(), notificationRecordId, beforeStatus.name(), status);
    } else {
      return pipelineRecordStepRepository.updateStepStatusByRecordId(notificationType.name(), pipelineRecordId, notificationRecordId, beforeStatus.name(), status);
    }

  }

  private static PipelineRecordEntryDto toEntryDto(final PipelineRecordEntity entity, final List<PipelineRecordStepDto> steps) {
    return PipelineRecordEntryDto.builder()
        .id(entity.getId())
        .pipelineId(entity.getPipelineId())
        .pipelineName(entity.getPipelineName())
        .billingKey(entity.getBillingKey())
        .receiverNumber(entity.getReceiverNumber())
        .pipelineRecordStatus(PipelineRecordStatus.valueOf(entity.getPipelineStatus()))
        .steps(steps)
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static PipelineRecordStepDto toStepDto(final PipelineRecordStepEntity entity) {
    return PipelineRecordStepDto.builder()
        .id(entity.getId())
        .productId(entity.getProductId())
        .pipelineRecordId(entity.getPipelineRecordId())
        .pipelineId(entity.getPipelineId())
        .pipelineStepId(entity.getPipelineStepId())
        .notificationRecordId(entity.getNotificationRecordId())
        .notificationType(NotificationType.valueOf(entity.getNotificationType()))
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .order(entity.getOrder())
        .pipelineStepStatus(PipelineRecordStepStatus.valueOf(entity.getPipelineStepStatus()))
        .build();
  }

}
