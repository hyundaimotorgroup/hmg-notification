package com.hmg.notification.base.domain.whatsapp.record;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppInboundMessageResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppSearchOption;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppInboundMessage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecord;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecordEntry;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.UpdateWhatsAppRecordDeliveryReport;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.UpdateWhatsAppRecordSeen;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.common.support.type.ItemSlice;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppRecordDetailDto;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class WhatsAppRecordService {

  private final WhatsAppRecordEntryRepository recordEntryRepository;
  private final WhatsAppRecordRepository recordRepository;
  private final WhatsAppInboundMessageRepository inboundMessageRepository;

  public WhatsAppRecordService(
      final WhatsAppRecordEntryRepository recordEntryRepository,
      final WhatsAppRecordRepository recordRepository,
      final WhatsAppInboundMessageRepository inboundMessageRepository) {
    this.recordEntryRepository = recordEntryRepository;
    this.recordRepository = recordRepository;
    this.inboundMessageRepository = inboundMessageRepository;
  }

  @Transactional(readOnly = true)
  public WhatsAppRecordEntryResult getRecordEntry(UUID recordEntryId) {
    try {
      final var entity = recordEntryRepository.findByIdAndCreatedAtAfter(recordEntryId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_ENTRY_LOAD_ERROR);
      }

      return entity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to load WhatsApp record entry; {}",
          recordEntryId,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public ItemSlice<WhatsAppRecordDetailDto> getRecordSlice(
      final UUID productId,
      final Set<String> sectors,
      final WhatsAppSearchOption searchOption,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate,
      final Integer page,
      final Integer size) {
    try {
      final var spec = SpecBuilder.builder(WhatsAppRecordEntity.class)
          .ifNonNull(productId, WhatsAppRecordSpecs::equalProductId)
          .between(fromDate, toDate, WhatsAppRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recipient(), WhatsAppRecordSpecs::equalRecipientNumber)
          .ifNonNull(searchOption.sender(), WhatsAppRecordSpecs::equalSender)
          .ifNonNull(searchOption.recordEntryId(), WhatsAppRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.status(), WhatsAppRecordSpecs::equalStatus)
          .ifNonNull(searchOption.templateId(), WhatsAppRecordSpecs::equalTemplateId)
          .ifNonNull(searchOption.templateName(), WhatsAppRecordSpecs::equalTemplateName)
          .build();
      final var entitySlice = recordRepository.findAll(
          spec,
          sectors,
          PageRequest.of(
              page,
              size,
              Sort.by(Sort.Direction.DESC, "createdAt")));

      return ItemSlice.<WhatsAppRecordDetailDto>builder()
          .items(entitySlice.map(WhatsAppRecordEntity::toDetailDto).toList())
          .hasNext(entitySlice.hasNext())
          .hasPrevious(entitySlice.hasPrevious())
          .build();
    } catch (final PersistenceException e) {
      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_SLICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public WhatsAppRecordDetailDto getRecord(
      final UUID productId,
      final UUID recordEntryId,
      final Long recordNumber,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate) {
    try {
      final var entity = recordRepository.findByProductIdAndEntryIdAndGlobalUniqueIdAndCreatedAtBetween(
          productId,
          recordEntryId,
          recordNumber,
          fromDate,
          toDate);

      if (entity == null) {
        throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_SINGLE_LOAD_ERROR);
      }

      return entity.toDetailDto();
    } catch (final PersistenceException e) {
      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_SINGLE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public Long countRecords(
      final UUID productId,
      final String trackingKey,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate) {
    try {
      if (StringUtils.isBlank(trackingKey)) {
        return recordRepository.countByProductIdAndCreatedAtBetween(productId, fromDate, toDate);
      }

      return recordRepository.countByProductIdAndTrackingKeyLikeAndCreatedAtBetween(
          productId,
          trackingKey + "%",
          fromDate,
          toDate);
    } catch (final PersistenceException e) {
      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_COUNT_ERROR, e);
    }
  }

  @Transactional
  public WhatsAppRecordEntryResult createRecordEntry(final CreateWhatsAppRecordEntry recordEntry) {
    try {
      final var entity = WhatsAppRecordEntryEntity.of(recordEntry);
      final var savedEntity = recordEntryRepository.save(entity);

      return savedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to save WhatsApp record entry; {}",
          recordEntry,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public WhatsAppRecordResult createRecord(final CreateWhatsAppRecord record) {
    try {
      final var entity = WhatsAppRecordEntity.initializeWithRequestAccepted(record);
      final var savedEntity = recordRepository.save(entity);

      return savedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to save WhatsApp record; {}",
          record,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsRequestSubmitting(final Long recordId) {
    try {
      final var entity = recordRepository.findByIdAndCreatedAtAfter(
          recordId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
      }
      if (WhatsAppRecordStatusType.REQUEST_SUBMITTING.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(WhatsAppRecordStatusType.REQUEST_SUBMITTING);
      }
      final var savedEntity = recordRepository.save(entity);

      return savedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update WhatsApp record status to REQUEST_SUBMITTING; recordId: {}",
          recordId,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsRequestSubmitted(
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
        throw WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
      }
      if (WhatsAppRecordStatusType.REQUEST_SUBMITTED.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(WhatsAppRecordStatusType.REQUEST_SUBMITTED);
        entity.setVendorRequestId(vendorRequestId);
        entity.setVendorMessageId(vendorMessageId);
        entity.setVendorSendResultCode(vendorResultCode);
        entity.setVendorSendResultStatus(vendorResultStatus);
        entity.setSubmittedAt(ZonedDateTime.now());

        final var savedEntity = recordRepository.save(entity);
        return savedEntity.toDetailDto();
      }

      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update WhatsApp record status to REQUEST_SUBMITTED; recordId: {}, vendorRequestId: {}, vendorMessageId: {}, vendorResultCode: {}, vendorResultStatus: {}",
          recordId,
          vendorRequestId,
          vendorMessageId,
          vendorResultCode,
          vendorResultStatus,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsRequestFailed(final Long recordId, final String failedReason) {
    try {
      final var entity = recordRepository.findByIdAndCreatedAtAfter(
          recordId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
      }
      if (WhatsAppRecordStatusType.REQUEST_FAILED.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(WhatsAppRecordStatusType.REQUEST_FAILED);
        entity.setFailedAt(ZonedDateTime.now());
        entity.setFailedReason(failedReason);

        final var savedEntity = recordRepository.save(entity);
        return savedEntity.toDetailDto();
      }

      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update WhatsApp record status to REQUEST_FAILED; recordId: {}, failedReason: {}",
          recordId, failedReason, e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsRequestCanceled(final Long recordId) {
    try {
      final var entity = recordRepository.findByIdAndCreatedAtAfter(
          recordId,
          ZonedDateTime.now()
              .minusDays(7));
      if (entity == null) {
        throw WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
      }
      if (WhatsAppRecordStatusType.REQUEST_CANCELED.previous()
          .contains(entity.getStatus())) {
        entity.setStatus(WhatsAppRecordStatusType.REQUEST_CANCELED);

        final var savedEntity = recordRepository.save(entity);
        return savedEntity.toDetailDto();
      }

      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
    } catch (final PersistenceException e) {
      log.debug(
          "Failed to update WhatsApp record status to REQUEST_CANCELED; recordId: {}",
          recordId,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public WhatsAppRecordResult getRecordByVendorMessageId(final String vendorMessageId) {
    try {
      final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(vendorMessageId, ZonedDateTime.now()
              .minusDays(30))
          .orElseThrow(() -> WhatsAppException.of(
              "WhatsApp record not found",
              ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR));

      return entity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug("Failed to load WhatsApp record by vendorMessageId; {}", vendorMessageId, e);
      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public WhatsAppInboundMessageResult createInboundMessage(final CreateWhatsAppInboundMessage record) {
    try {
      final var entity = WhatsAppInboundMessageEntity.of(record);
      final var savedEntity = inboundMessageRepository.save(entity);

      return savedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      log.debug("Failed to save WhatsApp inbound record; {}", record, e);
      throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_CREATING_ERROR, e);
    }
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsDelivered(final UpdateWhatsAppRecordDeliveryReport report) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(report.vendorMessageId(), ZonedDateTime.now()
            .minusDays(7))
        .orElseThrow(() -> WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR));
    if (WhatsAppRecordStatusType.DELIVERED.previous()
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

      final var savedEntity = recordRepository.save(entity);
      return savedEntity.toDetailDto();
    }

    throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
  }

  @Transactional
  public WhatsAppRecordResult updateRecordStatusAsDeliveryFailed(final UpdateWhatsAppRecordDeliveryReport report) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(report.vendorMessageId(), ZonedDateTime.now()
            .minusDays(7))
        .orElseThrow(() -> WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR));
    if (WhatsAppRecordStatusType.DELIVERY_FAILED.previous()
        .contains(entity.getStatus())) {
      entity.setStatus(report.status());
      entity.setFailedAt(report.doneAt());
      entity.setFailedReason(report.failedReason());
      entity.setVendorDeliveryResultCode(report.vendorDeliveryResultCode());
      entity.setVendorDeliveryResultStatus(report.vendorDeliveryResultStatus());
      entity.setVendorDeliveryErrorCode(report.vendorDeliveryErrorCode());
      entity.setVendorDeliveryErrorStatus(report.vendorDeliveryErrorStatus());

      final var savedEntity = recordRepository.save(entity);
      return savedEntity.toDetailDto();
    }

    throw WhatsAppException.of(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR);
  }

  @Transactional
  public WhatsAppRecordResult updateRecordSeen(final UpdateWhatsAppRecordSeen seen) {
    final var entity = recordRepository.findByVendorMessageIdAndCreatedAtAfter(seen.vendorMessageId(), ZonedDateTime.now()
            .minusDays(7))
        .orElseThrow(() -> WhatsAppException.of(
            "WhatsApp record entity not found",
            ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR));
    entity.setSeenAt(seen.seenAt());

    final var savedEntity = recordRepository.save(entity);
    return savedEntity.toDetailDto();
  }

}
