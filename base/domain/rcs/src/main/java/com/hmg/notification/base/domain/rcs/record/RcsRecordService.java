package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsInboundMessageResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordEntryResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsInboundMessage;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsRecord;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsRecordEntry;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.UpdateRcsRecordDeliveryReport;
import com.hmg.notification.base.common.dto.rcs.record.crud.RcsSearchOption;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.support.type.ItemSlice;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.rcs.record.dto.RcsInboundMessageDetailDto;
import com.hmg.notification.base.domain.rcs.record.model.dto.RcsRecordDetailDto;
import com.hmg.notification.base.domain.rcs.record.model.dto.RcsRecordEntryDetailDto;
import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntryEntity;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.UpdateRcsRecordSeenDto;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RcsRecordService {

  private final RcsRecordEntryRepository recordEntryRepository;
  private final RcsRecordRepository recordRepository;
  private final RcsInboundMessageRepository inboundMessageRepository;

  @Transactional
  public RcsRecordEntryResult createRecordEntry(final CreateRcsRecordEntry recordEntry) {
    try {
      final var entity = toEntryEntity(recordEntry);
      final var savedEntity = recordEntryRepository.save(entity);

      return toDetailDto(savedEntity);
    } catch (final PersistenceException e) {
      log.debug("Failed to save record entry; {}", recordEntry, e);
      throw RcsException.of(ErrorType.RCS_RECORD_ENTRY_CREATING_ERROR, e);
    }
  }

  @Transactional
  public RcsRecordResult createRecord(final CreateRcsRecord createRcsRecord) {
    try {
      final var entity = toRecordEntity(createRcsRecord);
      final var savedEntity = recordRepository.save(entity);

      return toDetailDto(savedEntity);
    } catch (final PersistenceException e) {
      log.debug("Failed to save record; {}", createRcsRecord, e);
      throw RcsException.of(ErrorType.RCS_RECORD_CREATING_ERROR, e);
    }
  }

  @Transactional
  public RcsRecordResult updateRecordStatusAsRequestSubmitting(final Long recordId) {
    try {
      final var entity = recordRepository.findByIdAndCreatedAtAfter(
          recordId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw RcsException.of(
            "RCS record entity not found",
            ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
      }
      if (RcsRecordStatusType.REQUEST_SUBMITTING.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(RcsRecordStatusType.REQUEST_SUBMITTING);

        final var savedEntity = recordRepository.save(entity);

        return toDetailDto(savedEntity);
      }

      throw RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update record status to REQUEST_SUBMITTING; recordId: {}",
          recordId,
          e);
      throw RcsException.of(
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public RcsRecordResult updateRecordStatusAsRequestSubmitted(
      final Long recordId,
      final String vendorRequestId,
      final String vendorMessageId,
      final String vendorResultCode,
      final String vendorResultStatus
  ) {
    try {
      final var entity = recordRepository.findByIdAndCreatedAtAfter(
          recordId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw RcsException.of(
            "Rcs record entity not found",
            ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
      }
      if (RcsRecordStatusType.REQUEST_SUBMITTED.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(RcsRecordStatusType.REQUEST_SUBMITTED);
        entity.setVendorRequestId(vendorRequestId);
        entity.setVendorMessageId(vendorMessageId);
        entity.setVendorSendResultCode(vendorResultCode);
        entity.setVendorSendResultStatus(vendorResultStatus);
        entity.setSubmittedAt(ZonedDateTime.now());

        final var savedEntity = recordRepository.save(entity);
        return toDetailDto(savedEntity);
      }

      throw RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update record status to REQUEST_SUBMITTED; {}",
          recordId,
          e);
      throw RcsException.of(
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public RcsRecordResult updateRecordStatusAsRequestFailed(final Long recordId, final String failedReason) {
    try {
      final var entity = recordRepository.findById(recordId)
          .orElseThrow(() -> RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR));
      entity.setStatus(RcsRecordStatusType.REQUEST_FAILED);
      entity.setFailedAt(ZonedDateTime.now());
      entity.setFailedReason(failedReason);
      recordRepository.save(entity);

      return toDetailDto(entity);
    } catch (final PersistenceException e) {
      log.debug("Failed to update record status to REQUEST_FAILED; recordId={}", recordId, e);
      throw RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public RcsRecordResult updateRecordStatusAsDelivered(final UpdateRcsRecordDeliveryReport report) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(
        report.vendorMessageId(), ZonedDateTime.now().minusDays(7));

    if (entity == null) {
      throw RcsException.of(
          "Rcs record entity not found",
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR
      );
    }

    if (RcsRecordStatusType.DELIVERED.previous()
        .contains(entity.getStatus())) {
      entity.setStatus(report.status());
      entity.setVendorDeliveryResultCode(report.vendorDeliveryResultCode());
      entity.setVendorDeliveryResultStatus(report.vendorDeliveryResultStatus());
      entity.setVendorDeliveryErrorCode(report.vendorDeliveryErrorCode());
      entity.setVendorDeliveryErrorStatus(report.vendorDeliveryErrorStatus());
      entity.setDeliveredAt(report.doneAt());
      entity.setTotalMessagePrice(report.totalMessagePrice());
      entity.setTotalMessageParts(report.totalMessageParts());
      entity.setCurrency(report.currency());
      entity.setTrafficType(report.trafficType());

      final var savedEntity = recordRepository.save(entity);
      return toDetailDto(savedEntity);
    }

    throw RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
  }

  @Transactional
  public RcsRecordResult updateRecordStatusAsDeliveryFailed(final UpdateRcsRecordDeliveryReport report) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(
        report.vendorMessageId(), ZonedDateTime.now().minusDays(7));

    if (entity == null) {
      throw RcsException.of(
          "Rcs record entity not found",
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR
      );
    }

    if (RcsRecordStatusType.DELIVERY_FAILED.previous()
        .contains(entity.getStatus())) {
      entity.setStatus(report.status());
      entity.setFailedAt(report.doneAt());
      entity.setFailedReason(report.failedReason());
      entity.setVendorDeliveryResultCode(report.vendorDeliveryResultCode());
      entity.setVendorDeliveryResultStatus(report.vendorDeliveryResultStatus());
      entity.setVendorDeliveryErrorCode(report.vendorDeliveryErrorCode());
      entity.setVendorDeliveryErrorStatus(report.vendorDeliveryErrorStatus());
      entity.setTrafficType(report.trafficType());

      final var savedEntity = recordRepository.save(entity);
      return toDetailDto(savedEntity);
    }

    throw RcsException.of(ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
  }

  @Transactional
  public RcsRecordResult updateRecordSeen(
      final UpdateRcsRecordSeenDto seen
  ) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(
        seen.vendorMessageId(),
        ZonedDateTime.now().minusDays(7)
    );

    if (entity == null) {
      throw RcsException.of(
          "Rcs record entity not found",
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR
      );
    }

    entity.setSeenAt(seen.seenAt());

    final var savedEntity = recordRepository.save(entity);

    return toDetailDto(savedEntity);
  }

  @Transactional(readOnly = true)
  public RcsRecordResult getRecordByVendorMessageId(String vendorMessageId) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(
        vendorMessageId,
        ZonedDateTime.now().minusDays(30)
    );

    if (entity == null) {
      throw RcsException.of(
          "Rcs record entity not found",
          ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR
      );
    }

    return toDetailDto(entity);
  }

  @Transactional
  public RcsInboundMessageResult createInboundMessage(
      final CreateRcsInboundMessage record
  ) {
    try {
      final var entity = RcsInboundMessageEntity.builder()
          .productId(record.productId())
          .applicationId(record.applicationId())
          .recordEntryId(record.recordEntryId())
          .recordId(record.recordId())
          .vendorMessageId(record.vendorMessageId())
          .sender(record.sender())
          .recipientNumber(record.recipientNumber())
          .messageJson(record.messageJson())
          .receivedAt(record.receivedAt())
          .totalMessagePrice(record.totalMessagePrice())
          .currency(record.currency())
          .trafficType(record.trafficType())
          .build();
      final var savedEntity = inboundMessageRepository.save(entity);

      return toDetailDto(savedEntity);
    } catch (PersistenceException e) {
      log.debug("Failed to save inbound record; {}", record, e);
      throw RcsException.of(ErrorType.RCS_RECORD_CREATING_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public ItemSlice<? extends RcsRecordResult> getRecordSlice(
      final UUID productId,
      final Set<String> sectors,
      final RcsSearchOption searchOption,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate,
      final Integer page,
      final Integer size) {
    try {
      final var specs = SpecBuilder.builder(RcsRecordEntity.class)
          .ifNonNull(productId, RcsRecordSpecs::equalProductId)
          .between(fromDate, toDate, RcsRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recipientNumber(), RcsRecordSpecs::equalRecipientNumber)
          .ifNonNull(searchOption.sender(), RcsRecordSpecs::equalSender)
          .ifNonNull(searchOption.recordEntryId(), RcsRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.status(), RcsRecordSpecs::equalStatus)
          .ifNonNull(searchOption.templateId(), RcsRecordSpecs::equalTemplateId)
          .ifNonNull(searchOption.templateName(), RcsRecordSpecs::equalTemplateName)
          .build();

      final var pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

      final var entitySlice = recordRepository.findAll(specs, sectors, pageRequest);
      final var items = Streams.of(entitySlice)
          .map(RcsRecordService::toDetailDto)
          .toList();

      return ItemSlice.<RcsRecordDetailDto>builder()
          .items(items)
          .hasNext(entitySlice.hasNext())
          .hasPrevious(entitySlice.hasPrevious())
          .build();
    } catch (final PersistenceException e) {
      throw RcsException.of(ErrorType.RCS_RECORD_SLICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public Long countRecord(
      final UUID productId,
      final String trackingKey,
      final ZonedDateTime from,
      final ZonedDateTime to) {
    try {
      if (StringUtils.isBlank(trackingKey)) {
        return recordRepository.countByProductIdAndCreatedAtBetween(productId, from, to);
      }

      return recordRepository.countByProductIdAndTrackingKeyLikeAndCreatedAtBetween(
          productId,
          trackingKey + "%",
          from,
          to
      );
    } catch (PersistenceException e) {
      throw RcsException.of(ErrorType.RCS_RECORD_COUNT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public RcsRecordResult getRecord(
      final UUID productId,
      final UUID recordEntryId,
      final Long recordNumber,
      final ZonedDateTime from,
      final ZonedDateTime to) {
    try {
      final var entity = recordRepository.findByProductIdAndEntryIdAndGlobalUniqueIdAndCreatedAtBetween(
          productId,
          recordEntryId,
          recordNumber,
          from,
          to
      );

      if (entity == null) {
        throw RcsException.of(ErrorType.RCS_RECORD_SINGLE_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw RcsException.of(ErrorType.RCS_RECORD_SINGLE_LOAD_ERROR, e);
    }
  }

  private static RcsRecordEntryEntity toEntryEntity(final CreateRcsRecordEntry entry) {
    return RcsRecordEntryEntity.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .templateId(entry.templateId())
        .templateName(entry.templateName())
        .trackingKey(entry.trackingKey())
        .messageMode(entry.messageMode())
        .vendorTarget(entry.vendorTarget())
        .sendType(entry.sendType())
        .requestClosedAt(entry.requestClosedAt())
        .submitClosedAt(entry.submitClosedAt())
        .scheduledAt(entry.scheduledAt())
        .build();
  }

  private static RcsRecordEntryDetailDto toDetailDto(final RcsRecordEntryEntity entity) {
    return RcsRecordEntryDetailDto.builder()
        .entryId(entity.getId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .trackingKey(entity.getTrackingKey())
        .messageMode(entity.getMessageMode())
        .vendorTarget(entity.getVendorTarget())
        .sendType(entity.getSendType())
        .requestClosedAt(entity.getRequestClosedAt())
        .submitClosedAt(entity.getSubmitClosedAt())
        .scheduledAt(entity.getScheduledAt())
        .canceledAt(entity.getCanceledAt())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static RcsRecordEntity toRecordEntity(final CreateRcsRecord createRcsRecord) {
    return RcsRecordEntity.builder()
        .productId(createRcsRecord.productId())
        .applicationId(createRcsRecord.applicationId())
        .entryId(createRcsRecord.entryId())
        .globalUniqueId(createRcsRecord.globalUniqueId())
        .templateId(createRcsRecord.templateId())
        .templateName(createRcsRecord.templateName())
        .payloadId(createRcsRecord.payloadId())
        .parameter(ObjectMapperUtils.serializedToString(createRcsRecord.parameter()))
        .sendType(createRcsRecord.sendType())
        .messageMode(createRcsRecord.messageMode())
        .sender(createRcsRecord.sender())
        .trackingKey(createRcsRecord.trackingKey())
        .idempotencyKey(createRcsRecord.idempotencyKey())
        .recipientNumber(createRcsRecord.recipientNumber())
        .countryCode(createRcsRecord.countryCode())
        .vendorTarget(createRcsRecord.vendorTarget())
        .requestedAt(ZonedDateTime.now())
        .status(RcsRecordStatusType.REQUEST_ACCEPTED)
        .build();
  }

  private static RcsRecordDetailDto toDetailDto(final RcsRecordEntity entity) {
    return RcsRecordDetailDto.builder()
        .recordId(entity.getId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .entryId(entity.getEntryId())
        .globalUniqueId(entity.getGlobalUniqueId())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .payloadId(entity.getPayloadId())
        .messageMode(entity.getMessageMode())
        .sender(entity.getSender())
        .trackingKey(entity.getTrackingKey())
        .idempotencyKey(entity.getIdempotencyKey())
        .sendType(entity.getSendType())
        .recipientNumber(entity.getRecipientNumber())
        .countryCode(entity.getCountryCode())
        .status(entity.getStatus())
        .vendorTarget(entity.getVendorTarget())
        .vendorRequestId(entity.getVendorRequestId())
        .vendorMessageId(entity.getVendorMessageId())
        .requestedAt(entity.getRequestedAt())
        .submittedAt(entity.getSubmittedAt())
        .deliveredAt(entity.getDeliveredAt())
        .failedAt(entity.getFailedAt())
        .seenAt(entity.getSeenAt())
        .vendorSendResultCode(entity.getVendorSendResultCode())
        .vendorSendResultStatus(entity.getVendorSendResultStatus())
        .vendorDeliveryResultCode(entity.getVendorDeliveryResultCode())
        .vendorDeliveryResultStatus(entity.getVendorDeliveryResultStatus())
        .vendorDeliveryErrorCode(entity.getVendorDeliveryErrorCode())
        .vendorDeliveryErrorStatus(entity.getVendorDeliveryErrorStatus())
        .totalMessageParts(entity.getTotalMessageParts())
        .totalMessagePrice(entity.getTotalMessagePrice())
        .currency(entity.getCurrency())
        .trafficType(entity.getTrafficType())
        .failedReason(entity.getFailedReason())
        .ableToResend(entity.getAbleToResend())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static RcsInboundMessageResult toDetailDto(final RcsInboundMessageEntity entity) {
    return RcsInboundMessageDetailDto.builder()
        .id(entity.getId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .recordEntryId(entity.getRecordEntryId())
        .recordId(entity.getRecordId())
        .vendorMessageId(entity.getVendorMessageId())
        .sender(entity.getSender())
        .recipientNumber(entity.getRecipientNumber())
        .messageJson(entity.getMessageJson())
        .receivedAt(entity.getReceivedAt())
        .totalMessagePrice(entity.getTotalMessagePrice())
        .currency(entity.getCurrency())
        .trafficType(entity.getTrafficType())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

}