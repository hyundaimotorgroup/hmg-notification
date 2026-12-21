package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeySmsRecordProjection;
import com.hmg.notification.base.common.dto.sms.enumerate.AwsEumSmsMessageStatus;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.record.SmsRecordSearchOptions;
import com.hmg.notification.base.common.utils.SafeNullUtils;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByApplicationDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByProductDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRequestDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordEntryDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordStats;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateAwsRecordStatusDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateSmsRecordEntryClosedAtDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SmsRecordService {

  private static final int RECORD_UPDATED_STATUS_DAY = 4;
  private static final int MAX_RECORD_UPDATED_STATUS_DAY = 90;
  private static final int RECORD_RETRY_MONTHS = 3;

  private final SmsRecordEntryRepository entryRepository;
  private final SmsRecordRepository recordRepository;
  private final SmsRecordPreEncryptedRepository preEncryptedRecordRepository;
  private final EncryptedColumnConverter encryptedColumnConverter;

  public SmsRecordService(
      @NonNull final SmsRecordEntryRepository smsRecordEntryRepository,
      @NonNull final SmsRecordRepository smsRecordRepository,
      @NonNull final SmsRecordPreEncryptedRepository preEncryptedRecordRepository,
      @NonNull final EncryptedColumnConverter encryptedColumnConverter) {
    this.entryRepository = smsRecordEntryRepository;
    this.recordRepository = smsRecordRepository;
    this.preEncryptedRecordRepository = preEncryptedRecordRepository;
    this.encryptedColumnConverter = encryptedColumnConverter;
  }

  private static SmsRecordEntryDetailDto toDetailDto(final SmsRecordEntryEntity entity) {
    return SmsRecordEntryDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .entryId(entity.getId())
        .sendType(entity.getSendType())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .type(entity.getType())
        .deliveryType(entity.getDeliveryType())
        .senderNumber(entity.getSenderNumber())
        .optOutType(entity.getOptOutType())
        .optOutNumber(entity.getOptOutNumber())
        .messageSizeLimitPolicy(entity.getMessageSizeLimitPolicy())
        .resendStatus(entity.getResendStatus())
        .resentByRecordId(entity.getResentByRecordId())
        .scheduledAt(entity.getScheduledAt())
        .publishedAt(entity.getPublishedAt())
        .requestClosedAt(entity.getRequestClosedAt())
        .submitClosedAt(entity.getSubmitClosedAt())
        .canceledAt(entity.getCanceledAt())
        .build();
  }

  private static SmsRecordDetailDto toDetailDto(final SmsRecord entity) {
    return SmsRecordDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .entryId(entity.getUniqueKey().getEntryId())
        .collectorId(entity.getUniqueKey().getCollectorId())
        .recordSequence(entity.getUniqueKey().getRecordSequence())
        .payloadId(entity.getPayloadId())
        .templateId(entity.getTemplateId())
        .billingKey(entity.getBillingKey())
        .templateName(entity.getTemplateName())
        .recordId(entity.getId())
        .senderNumber(entity.getSenderNumber())
        .recipientNumber(entity.getRecipientNumber())
        .optOutNumber(entity.getOptOutNumber())
        .optOutType(entity.getOptOutType())
        .countryCode(entity.getCountryCode())
        .deliveryType(entity.getDeliveryType())
        .requestTarget(EnumUtils.getEnum(SmsTargetType.class, entity.getRequestTarget()))
        .type(EnumUtils.getEnum(SmsType.class, entity.getType()))
        .deliveryType(entity.getDeliveryType())
        .status(SmsRecordStatusType.valueOf(entity.getStatus()))
        .title(entity.getTitle())
        .body(entity.getBody())
        .requestedAt(entity.getRequestedAt())
        .submittedAt(entity.getSubmittedAt())
        .deliveredAt(entity.getDeliveredAt())
        .failedAt(entity.getFailedAt())
        .failedReason(entity.getFailedReason())
        .resultCode(entity.getCspResultCode())
        .ableToResend(entity.getAbleToResend())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  public static SmsRecordEntity toEntity(final CreateSmsRecordDto createRecord) {
    return SmsRecordEntity.builder()
        .productId(createRecord.productId())
        .applicationId(createRecord.applicationId())
        .uniqueKey(createRecord.getUniqueKey())
        .payloadId(createRecord.payloadId())
        .templateId(createRecord.templateId())
        .billingKey(createRecord.billingKey())
        .templateName(createRecord.templateName())
        .senderNumber(createRecord.senderNumber())
        .recipientNumber(createRecord.recipientNumber())
        .optOutNumber(createRecord.optOutNumber())
        .optOutType(createRecord.optOutType())
        .countryCode(createRecord.countryCode())
        .type(createRecord.type().toString())
        .deliveryType(createRecord.deliveryType())
        .title(createRecord.title())
        .body(createRecord.body())
        .status(createRecord.status().toString())
        .requestTarget(createRecord.requestTarget().toString())
        .requestId(createRecord.requestId())  // TODO to be deprecated
        .recipientSeq(createRecord.recipientSeq())  // TODO to be deprecated
        .cspMessageId(createRecord.requestId())
        .cspRecipientSeq(createRecord.recipientSeq())
        .requestedAt(createRecord.requestedAt())
        .submittedAt(createRecord.submittedAt())
        .failedAt(createRecord.failedAt())
        .failedReason(createRecord.failedReason())
        .ableToResend(createRecord.ableToResend())
        .build();
  }

  public SmsRecordPreEncryptedEntity toEncryptedEntity(final CreateSmsRecordDto createRecord) {
    return new SmsRecordPreEncryptedEntity(toEntity(createRecord), encryptedColumnConverter);
  }


  @Transactional
  public SmsRecordEntryDetailDto createEntry(
      final UUID productId,
      final UUID applicationId,
      final SendType sendType,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final String senderNumber,
      final UUID templateId,
      final String templateName,
      final SmsType type,
      final SmsDeliveryType deliveryType,
      final String optOutNumber,
      final SmsOptOutType optOutType) {
    try {
      var entity = SmsRecordEntryEntity.builder()
          .productId(productId)
          .applicationId(applicationId)
          .sendType(sendType)
          .messageSizeLimitPolicy(messageSizeLimitPolicy
              == null ? MessageSizeLimitPolicy.FAILED : messageSizeLimitPolicy)
          .senderNumber(senderNumber)
          .templateId(templateId)
          .templateName(templateName)
          .deliveryType(deliveryType)
          .type(SafeNullUtils.safeToString(type))
          .optOutType(optOutType)
          .optOutNumber(optOutNumber)
          .publishedAt(ZonedDateTime.now())
          .build();

      var insertedEntity = entryRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Sms record creation failed; applicationId: {}", applicationId, e);
      throw SmsException.of(
          "Failed to create sms record; " + applicationId,
          ErrorType.SMS_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordEntryDetailDto createEntry(CreateSmsRecordEntryDto createRecordEntry) {
    try {
      final var entity = SmsRecordEntryEntity.builder()
          .id(createRecordEntry.entryId())
          .productId(createRecordEntry.productId())
          .applicationId(createRecordEntry.applicationId())
          .sendType(createRecordEntry.sendType())
          .templateId(createRecordEntry.templateId())
          .templateName(createRecordEntry.templateName())
          .senderNumber(createRecordEntry.senderNumber())
          .type(Objects.toString(createRecordEntry.type()))
          .deliveryType(createRecordEntry.deliveryType())
          .optOutNumber(createRecordEntry.optOutNumber())
          .optOutType(createRecordEntry.optOutType())
          .messageSizeLimitPolicy(createRecordEntry.messageSizeLimitPolicy() == null ?
              MessageSizeLimitPolicy.FAILED :
              createRecordEntry.messageSizeLimitPolicy())
          .publishedAt(createRecordEntry.publishedAt())
          .requestClosedAt(createRecordEntry.requestClosedAt())
          .submitClosedAt(createRecordEntry.submitClosedAt())
          .scheduledAt(createRecordEntry.scheduledAt())
          .resentByRecordId(createRecordEntry.originalRecordId())
          .resendStatus(createRecordEntry.resendStatus())
          .build();

      final var insertedEntities = entryRepository.save(entity);
      return toDetailDto(insertedEntities);
    } catch (PersistenceException e) {
      log.debug(
          "Sms record entries creation failed; createRecordEntries: {}",
          createRecordEntry,
          e);
      throw SmsException.of(
          "Failed to create sms record entries;",
          ErrorType.SMS_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<SmsRecordEntryDetailDto> createEntry(
      List<CreateSmsRecordEntryDto> createRecordEntries) {
    try {
      var entities = createRecordEntries.stream()
          .filter(entry -> entryRepository.findById(entry.entryId()).isEmpty())
          .map(createRecordEntry ->
              SmsRecordEntryEntity.builder()
                  .id(createRecordEntry.entryId())
                  .productId(createRecordEntry.productId())
                  .applicationId(createRecordEntry.applicationId())
                  .sendType(createRecordEntry.sendType())
                  .templateId(createRecordEntry.templateId())
                  .templateName(createRecordEntry.templateName())
                  .type(Objects.toString(createRecordEntry.type(), null))
                  .deliveryType(createRecordEntry.deliveryType())
                  .senderNumber(createRecordEntry.senderNumber())
                  .optOutNumber(createRecordEntry.optOutNumber())
                  .optOutType(createRecordEntry.optOutType())
                  .messageSizeLimitPolicy(
                      createRecordEntry.messageSizeLimitPolicy() == null ? MessageSizeLimitPolicy.FAILED : createRecordEntry.messageSizeLimitPolicy())
                  .publishedAt(createRecordEntry.publishedAt())
                  .requestClosedAt(createRecordEntry.requestClosedAt())
                  .submitClosedAt(createRecordEntry.submitClosedAt())
                  .scheduledAt(createRecordEntry.scheduledAt())
                  .resentByRecordId(createRecordEntry.originalRecordId())
                  .build())
          .distinct()
          .toList();

      var insertedEntities = entryRepository.saveAll(entities);
      return insertedEntities.stream().map(SmsRecordService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug(
          "Sms record entries creation failed; createRecordEntries: {}",
          createRecordEntries,
          e);
      throw SmsException.of(
          "Failed to create sms record entries;",
          ErrorType.SMS_RECORD_ENTRIES_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordEntryDetailDto updateEntry(UpdateSmsRecordEntryClosedAtDto updateRecordEntry) {
    try {
      var entity = entryRepository.findById(updateRecordEntry.entryId()).orElse(null);

      if (entity == null) {
        throw SmsException.of(ErrorType.SMS_RECORD_ENTRY_LOAD_ERROR.getMessage(), ErrorType.SMS_RECORD_ENTRY_LOAD_ERROR);
      }

      if (updateRecordEntry.requestClosedAt() != null) {
        entity.setRequestClosedAt(updateRecordEntry.requestClosedAt());
      }
      if (updateRecordEntry.submitClosedAt() != null) {
        entity.setSubmitClosedAt(updateRecordEntry.submitClosedAt());
      }
      entity.setCanceledAt(updateRecordEntry.canceledAt());
      var updatedEntity = entryRepository.save(entity);
      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("SMS record entry update failed; entryId: {}", updateRecordEntry.entryId(), e);
      throw SmsException.of(
          "Failed to update SMS record entry;",
          ErrorType.SMS_RECORD_ENTRY_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto createRecord(final CreateSmsRecordDto createRecord) {
    try {
      final var entity = toEntity(createRecord);
      final var insertedEntity = recordRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record creation failure; createRecord: {}", createRecord, e);
      throw SmsException.of(
          "Failed to create sms record; " + createRecord,
          ErrorType.SMS_RECORD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<SmsRecordDetailDto> createRecord(final List<CreateSmsRecordDto> createRecords) {
    try {
      var createRecordMap = createRecords.stream()
          .collect(Collectors.toMap(
              CreateSmsRecordDto::getUniqueKey,
              Function.identity(),
              (c1, c2) -> c2));

      var entities = createRecordMap.values().stream().map(SmsRecordService::toEntity).toList();
      var insertedEntities = recordRepository.saveAll(entities);
      return insertedEntities.stream().map(SmsRecordService::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Sms records creation failure; createRecords: {}", createRecords, e);
      throw SmsException.of(
          "Failed to create sms records; ",
          ErrorType.SMS_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<SmsRecordDetailDto> createPreEncryptedRecord(
      final List<SmsRecordPreEncryptedEntity> entities) {
    try {
      var entitiesMap = entities.stream()
          .collect(Collectors.toMap(SmsRecord::getUniqueKey, Function.identity(), (c1, c2) -> c2));

      var insertedEntities = preEncryptedRecordRepository.saveAll(entitiesMap.values());
      return insertedEntities.stream().map(SmsRecordService::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Sms records creation failure; createRecords: {}", entities, e);
      throw SmsException.of(
          "Failed to create sms records; ",
          ErrorType.SMS_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordStatusAsRequestSubmitting(
      final SafeSearchByRecordDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; safeSearch: {}", safeSearch);
        throw SmsException.of(
            "Sms record not found; " + safeSearch,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(SmsRecordStatusType.class, entity.getStatus());

      if (!SmsRecordStatusType.REQUEST_SUBMITTING.previous().contains(status)) {
        log.debug(
            "Cannot update status to REQUEST_SUBMITTING; safeSearch: {}, status: {}",
            safeSearch,
            status);
        throw SmsException.of(
            "Not allowed to transit sms status into REQUEST_SUBMITTING; " + safeSearch + ", " + status,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(SmsRecordStatusType.REQUEST_SUBMITTING.toString());

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Sms record status updating to REQUEST_SUBMITTING failed; safeSearch: {}",
          safeSearch,
          e);
      throw SmsException.of(
          "Failed to update sms record status as REQUEST_FAILED; " + safeSearch,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordStatusAsRequestSubmitted(
      final SafeSearchByRecordDto safeSearch,
      final PhoneNumberBasedRecordIdentifier phoneNumberBasedRecordIdentifier) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug(
            "Sms record not found; safeSearch: {}, recordIdentifier: {}",
            safeSearch,
            phoneNumberBasedRecordIdentifier);
        throw SmsException.of(
            "Sms record not found; " + safeSearch + ", " + phoneNumberBasedRecordIdentifier,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(SmsRecordStatusType.class, entity.getStatus());

      if (!SmsRecordStatusType.REQUEST_SUBMITTED.previous().contains(status)) {
        log.debug(
            "Cannot update status to REQUEST_SUBMITTED; safeSearch: {}, status: {}",
            safeSearch,
            status);
        throw SmsException.of(
            "Not allowed to transit sms record status into REQUEST_SUBMITTED; " + safeSearch +
                ", " + status,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }
      status = SmsRecordStatusType.REQUEST_SUBMITTED;

      entity.setStatus(status.toString());
      entity.setRequestId(phoneNumberBasedRecordIdentifier.requestId());
      entity.setRecipientSeq(phoneNumberBasedRecordIdentifier.recipientSeq());
      entity.setCspMessageId(phoneNumberBasedRecordIdentifier.requestId());
      entity.setCspRecipientSeq(phoneNumberBasedRecordIdentifier.recipientSeq());
      entity.setSubmittedAt(ZonedDateTime.now());

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Sms record status updating to REQUEST_SUBMITTED failed; safeSearch: {}, recordIdentifier: {}",
          safeSearch,
          phoneNumberBasedRecordIdentifier,
          e);
      throw SmsException.of(
          "Failed to update sms record status as REQUEST_SUBMITTED; " + safeSearch,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordStatusAsRequestFailed(
      final SafeSearchByRecordDto safeSearch,
      final String reason) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; safeSearch: {}, reason: {}", safeSearch, reason);
        throw SmsException.of(
            "Sms record not found; " + safeSearch + ", " + reason,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(SmsRecordStatusType.class, entity.getStatus());

      if (!SmsRecordStatusType.REQUEST_FAILED.previous().contains(status)) {
        log.debug(
            "Cannot update status to REQUEST_FAILED; safeSearch: {}, status: {}",
            safeSearch,
            status);
        throw SmsException.of(
            "Not allowed to transit sms status into REQUEST_FAILED; " + safeSearch + ", " + status,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(SmsRecordStatusType.REQUEST_FAILED.toString());
      entity.setFailedAt(ZonedDateTime.now());
      entity.setFailedReason(reason);

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Sms record status updating to REQUEST_FAILED failed; safeSearch: {}, reason: {}",
          safeSearch,
          reason,
          e);
      throw SmsException.of(
          "Failed to update sms record status as REQUEST_FAILED; " + safeSearch + ", " + reason,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordStatusAsDelivered(
      final SafeSearchByRequestDto safeSearch,
      final ZonedDateTime deliveredAt) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(
          safeSearch.requestId(),
          safeSearch.recipientSeq(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; safeSearch: {}", safeSearch);
        throw SmsException.of(
            "Sms record not found; " + safeSearch,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(SmsRecordStatusType.class, entity.getStatus());

      if (!SmsRecordStatusType.DELIVERED.previous().contains(status)) {
        log.debug("Cannot update status to DELIVERED; safeSearch: {}", safeSearch);
        throw SmsException.of(
            "Not allowed to transit sms status into DELIVERED; " + safeSearch + ", " + status,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(SmsRecordStatusType.DELIVERED.toString());
      entity.setDeliveredAt(deliveredAt);

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record status updating to DELIVERED failed; safeSearch; {}", safeSearch);
      throw SmsException.of(
          "Failed to update sms record status as DELIVERED; " + safeSearch,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordStatusAsDeliveryFailed(
      final SafeSearchByRequestDto safeSearch,
      final String resultCode,
      final String resultStatus,
      final String failedReason,
      final ZonedDateTime failedAt) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(
          safeSearch.requestId(),
          safeSearch.recipientSeq(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; safeSearch: {}, reason: {}", safeSearch, resultCode);
        throw SmsException.of(
            "Sms record not found; " + safeSearch + ", " + resultCode,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(SmsRecordStatusType.class, entity.getStatus());

      if (!SmsRecordStatusType.DELIVERY_FAILED.previous().contains(status)) {
        log.debug("Cannot update status to DELIVERY_FAILED; safeSearch: {}", safeSearch);
        throw SmsException.of(
            "Not allowed to transit sms status into DELIVERY_FAILED; " + safeSearch + ", " + status,
            ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(SmsRecordStatusType.DELIVERY_FAILED.toString());
      entity.setFailedAt(failedAt);
      entity.setResultCode(resultCode);
      entity.setResultStatus(resultStatus);
      entity.setFailedReason(failedReason);

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record status updating to DELIVERY_FAILED failed; safeSearch; {}", safeSearch);
      throw SmsException.of(
          "Failed to update sms record status as DELIVERY_FAILED; " + safeSearch,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordSendResult(final UpdateAwsRecordStatusDto updateAwsRecordStatusDto) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(
          updateAwsRecordStatusDto.cspMessageId(),
          updateAwsRecordStatusDto.recipientSeq(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; updateRecordStatusDto: {}", updateAwsRecordStatusDto);
        throw SmsException.of(
            "Sms record not found; " + updateAwsRecordStatusDto,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      final var updatedEntity = applyEntityStatus(entity, updateAwsRecordStatusDto);

      var updatedRecord = recordRepository.save(updatedEntity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record status updating to DELIVERY_FAILED failed; updateRecordStatusDto; {}", updateAwsRecordStatusDto);
      throw SmsException.of(
          "Failed to update sms record status as DELIVERY_FAILED; " + updateAwsRecordStatusDto,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsRecordDetailDto updateRecordSendResult(final UpdateRecordStatusDto updateRecordStatusDto) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndCreatedAtBetween(
          updateRecordStatusDto.recordId(),
          updateRecordStatusDto.entryId(),
          now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Sms record not found; updateRecordStatusDto: {}", updateRecordStatusDto);
        throw SmsException.of(
            "Sms record not found; " + updateRecordStatusDto,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      var cspMessageId = updateRecordStatusDto.identifier() != null ? updateRecordStatusDto.identifier().requestId() : null;
      var cspRecipientSeq = updateRecordStatusDto.identifier() != null ? updateRecordStatusDto.identifier().recipientSeq() : null;

      entity.setCspMessageId(cspMessageId);
      entity.setCspRecipientSeq(cspRecipientSeq);
      entity.setRequestId(cspMessageId);
      entity.setRecipientSeq(cspRecipientSeq);
      entity.setStatus(updateRecordStatusDto.status().name());
      entity.setSubmittedAt(updateRecordStatusDto.timestamp());

      if (updateRecordStatusDto.status() == SmsRecordStatusType.REQUEST_FAILED) {
        entity.setFailedAt(updateRecordStatusDto.timestamp());
        entity.setFailedReason(updateRecordStatusDto.failedReason());
        entity.setAbleToResend(updateRecordStatusDto.ableToResend());
      }

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Failed to update sms record status; updateRecordStatusDto; {}", updateRecordStatusDto);
      throw SmsException.of(
          "Failed to update sms record status; " + updateRecordStatusDto,
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public int updateSmsRecordStatus(
      final Integer recordId,
      final SmsRecordStatusType beforeStatus,
      final SmsRecordStatusType afterStatus
  ) {
    try {
      return recordRepository.updateStatusByEntryId(recordId, beforeStatus.name(), afterStatus.name());
    } catch (PersistenceException e) {
      log.error("Updating Sms record status failure; recordId: {}, beforeStatus: {}, afterStatus: {}", recordId, beforeStatus, afterStatus, e);
      throw SmsException.of(
          String.format("Failed to update sms status. recordId=%s", recordId),
          ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<SmsRecordEntryDetailDto> getEntryPage(
      final SafeSearchByProductDto safeSearch) {
    try {
      var specs = SpecBuilder.builder(SmsRecordEntryEntity.class)
          .ifNonNull(safeSearch.productId(), SmsRecordEntrySpecs::equalProductId)
          .between(safeSearch.from(), safeSearch.to(), SmsRecordEntrySpecs::betweenFromToCreatedAt)
          .ifNonNullBiDirection(safeSearch.searchKeyword(), Objects.toString(safeSearch.searchField(), null), SmsRecordEntrySpecs::equalSearchKeywordBySearchField)
          .ifNonNull(safeSearch.status(), SmsRecordEntrySpecs::equalStatus)
          .ifNonNull(safeSearch.smsTypes(), SmsRecordEntrySpecs::inSmsTypes)
          .ifNonNull(safeSearch.sendType(), SmsRecordEntrySpecs::equalSendType)
          .build();

//      var entities = entryWithPayloadsRepository.findSliceAll(specs, safeSearch.pageRequest());
      var entities = entryRepository.findSliceAll(specs, safeSearch.pageRequest());

      return entities.map(SmsRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug("Sms record entries load failure; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to load sms record entries; " + safeSearch,
          ErrorType.SMS_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<SmsRecordEntryDetailDto> getEntryPage(
      final SafeSearchByApplicationDto safeSearch) {
    try {
      var specs = SpecBuilder.builder(SmsRecordEntryEntity.class)
          .ifNonNull(safeSearch.applicationId(), SmsRecordEntrySpecs::equalApplicationId)
          .between(safeSearch.from(), safeSearch.to(), SmsRecordEntrySpecs::betweenFromToCreatedAt)
          .ifNonNullBiDirection(safeSearch.searchKeyword(), Objects.toString(safeSearch.searchField(), null), SmsRecordEntrySpecs::equalSearchKeywordBySearchField)
          .ifNonNull(safeSearch.status(), SmsRecordEntrySpecs::equalStatus)
          .ifNonNull(safeSearch.smsTypes(), SmsRecordEntrySpecs::inSmsTypes)
          .ifNonNull(safeSearch.sendType(), SmsRecordEntrySpecs::equalSendType)
          .build();

      var entities = entryRepository.findSliceAll(specs, safeSearch.pageRequest());

      return entities.map(SmsRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug("Sms record entries load failure; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to load sms record entries; " + safeSearch,
          ErrorType.SMS_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsRecordEntryDetailDto getEntry(final SafeSearchBySingleRecordEntryDto safeSearch) {
    try {
      var entity = entryRepository.findByIdAndProductId(
          safeSearch.recordEntryId(),
          safeSearch.productId());

      if (entity == null) {
        throw SmsException.of(
            "Cannot find SMS record entry of given id; " + safeSearch.recordEntryId(),
            ErrorType.SMS_RECORD_ENTRY_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("SMS record entry loading failed; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to load SMS record entry; " + safeSearch,
          ErrorType.SMS_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<SmsRecordDetailDto> getRecordPage(final SafeSearchByRecordEntryDto safeSearch) {
    try {
      var entities = recordRepository.findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordEntryId(),
          safeSearch.applicationId(),
          safeSearch.from(),
          safeSearch.to(),
          safeSearch.pageRequest());

      return entities.map(SmsRecordService::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record load failure; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to load sms records; " + safeSearch,
          ErrorType.SMS_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<SmsRecordDetailDto> getRecords(
      @NotNull final UUID productId,
      final Set<String> sectors,
      @NotNull final SmsRecordSearchOptions searchOption,
      final PageRequest pageRequest) {
    var spec = SpecBuilder.builder(SmsRecordEntity.class)
        .ifNonNull(productId, SmsRecordSpecs::equalProductId)
        .between(searchOption.from(), searchOption.to(), SmsRecordSpecs::betweenFromToCreatedAt)
        .ifNonNull(searchOption.recordId(), SmsRecordSpecs::equalEntryId)
        .ifNonNull(searchOption.recipient(), SmsRecordSpecs::equalRecipientNumber)
        .ifNonNull(searchOption.sender(), SmsRecordSpecs::equalSenderNumber)
        .ifNonNull(searchOption.optOutNumber(), SmsRecordSpecs::equalOptOutNumber)
        .ifNonNull(searchOption.templateId(), SmsRecordSpecs::equalTemplateId)
        .ifNonNull(searchOption.templateName(), SmsRecordSpecs::equalTemplateName)
        .ifNonNull(searchOption.status(), SmsRecordSpecs::equalStatus)
        .ifNonNull(searchOption.smsType(), SmsRecordSpecs::inSmsTypes)
        .ifNonNull(searchOption.billingKey(), SmsRecordSpecs::equalBillingKey)
        .ifNonNull(searchOption.recordNumber(), SmsRecordSpecs::equalId)
        .build();

    var entities = recordRepository.findAll(spec, sectors, pageRequest);

    return entities.map(SmsRecordService::toDetailDto);
  }

  @Transactional(readOnly = true)
  public SmsRecordDetailDto getRecord(
      final SingleRecordSearchOptions searchOption,
      Set<String> sectors,
      UUID productId) {
    try {
      var spec = SpecBuilder.builder(SmsRecordEntity.class)
          .between(searchOption.from(), searchOption.to(), SmsRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), SmsRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.recordNumber(), SmsRecordSpecs::equalId)
          .ifNonNull(productId, SmsRecordSpecs::equalProductId)
          .build();
      var entity = recordRepository.findOne(spec, sectors);

      return SmsRecordService.toDetailDto(entity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Sms record loading failed; searchOption: {}",
          searchOption,
          e);
      throw SmsException.of(
          "Failed to load sms record; " + searchOption,
          ErrorType.SMS_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsRecordDetailDto getRecord(
      final UUID entryId,
      final Integer recordId,
      final UUID productId) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndProductIdAndUniqueKey_EntryIdAndCreatedAtBetween(
          recordId, productId, entryId, now.minusMonths(RECORD_RETRY_MONTHS), now);

      if (entity == null) {
        log.debug("Sms record not found; productId: {}, entryId: {}; recordId: {}", productId, entryId, recordId);
        throw SmsException.of(
            "Sms record not found; productId: " + productId + ", entryId: " + entryId + ", recordId: " + recordId,
            ErrorType.SMS_RECORD_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Sms record load failure; productId: {}; entryId: {}; recordId: {}", productId, entryId, recordId, e);
      throw SmsException.of(
          "Failed to load sms records; productId: " + productId + ", entryId:" + entryId + ", recordId: " + recordId,
          ErrorType.SMS_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<SmsRecordDetailDto> getRecordsUsingZeroOffset(
      @NotNull final UUID entryId,
      final Integer recordId,
      @NotNull final SmsRecordStatusType status,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      final PageRequest pageRequest) {
    try {
      var entities = recordRepository.findAllByEntryIdAndStatusZeroOffset(entryId, recordId, status.name(), from, to, pageRequest);

      return entities.map(SmsRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.error("Sms record load failure; recordEntryId: {}, recordId: {}", entryId, recordId, e);
      throw SmsException.of(
          String.format("Failed to load sms recordEntryId=%s, recordId=%s", entryId, recordId),
          ErrorType.SMS_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<SmsRecordStats> getRecordStats(final UUID productId, final UUID recordEntryId) {
    var now = ZonedDateTime.now();
    var list = recordRepository.findStatusCountByEntryId(productId, recordEntryId, now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY), now);

    return list.stream().map(
        it -> SmsRecordStats.builder()
            .status(SmsRecordStatusType.valueOf(it.getStatus()))
            .count(it.getCount())
            .build()
    ).toList();
  }

  private SmsRecordEntity applyEntityStatus(final SmsRecordEntity entity, final UpdateAwsRecordStatusDto updateAwsRecordStatusDto) {
    final var awsEumSmsMessageStatus = EnumUtils.getEnumIgnoreCase(AwsEumSmsMessageStatus.class, updateAwsRecordStatusDto.cspMessageStatus());

      /* TODO: If MMS message type is added in the future,
       Define AwsEumMmsMessageStatus and update the success evaluation logic accordingly. */
    if (awsEumSmsMessageStatus.isSuccessful()) {
      entity.setDeliveredAt(updateAwsRecordStatusDto.receiveDate());
      entity.setStatus(SmsRecordStatusType.DELIVERED.name());
    } else {
      entity.setFailedAt(updateAwsRecordStatusDto.receiveDate());
      entity.setStatus(SmsRecordStatusType.DELIVERY_FAILED.name());
    }

    entity.setCspMessageStatus(updateAwsRecordStatusDto.cspMessageStatus());
    entity.setCspResultCode(updateAwsRecordStatusDto.cspResultCode());
    entity.setTotalMessageParts(updateAwsRecordStatusDto.totalMessageParts());
    entity.setTotalMessagePrice(updateAwsRecordStatusDto.totalMessagePrice());
    entity.setTotalCarrierFee(updateAwsRecordStatusDto.totalCarrierFee());

    return entity;
  }

  @Transactional(readOnly = true)
  public SmsRecordEntryResult getRecordEntry(final UUID entryId) {
    try {
      var now = ZonedDateTime.now();
      var entity = entryRepository.findByIdAndCreatedAtBetween(entryId, now.minusMonths(RECORD_RETRY_MONTHS), now);

      if (entity == null) {
        log.error("Sms record entry not found; entryId: {}", entryId);
        throw SmsException.of(
            "Failed to load sms recordId; " + entryId,
            ErrorType.SMS_RECORD_ENTRIES_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.error("Sms record entry load failure; entryId: {}", entryId, e);
      throw SmsException.of(
          "Failed to load sms recordId; " + entryId,
          ErrorType.SMS_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  public Slice<BillingKeySmsRecordProjection> getBillingKeysPlatform(
      final UUID productId, final ZonedDateTime from, final ZonedDateTime to, final PageRequest pageRequest) {
    try {
      if (productId == null) {
        return recordRepository.findAllBillingKeyOnSms(from, to, pageRequest);
      }
      return recordRepository.findAllBillingKeyOnSmsWithProductId(productId, from, to, pageRequest);
    } catch (PersistenceException e) {
      log.debug("Billing key loading failed; productId: {}; from: {}, to: {}, pageRequest: {}", productId, from, to, pageRequest, e);
      throw AdminException.of(
          "Failed to load billing key;" + productId + "," + from + "," + to + "," + pageRequest,
          ErrorType.BILLING_KEY_LOAD_ERROR,
          e
      );
    }
  }
}
