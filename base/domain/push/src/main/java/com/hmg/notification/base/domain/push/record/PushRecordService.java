package com.hmg.notification.base.domain.push.record;

import static com.hmg.notification.base.common.utils.LambdaUtils.toMap;
import static com.hmg.notification.base.common.utils.LambdaUtils.tuples;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.common.dto.event.model.EventSendResult;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistoryUpdateResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.record.RecordPushSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.domain.event.message.model.dto.EventSendDetailDto;
import com.hmg.notification.base.domain.push.record.PushRecordTagEntity.Key;
import com.hmg.notification.base.domain.push.record.model.PushRecordStats;
import com.hmg.notification.base.domain.push.record.model.dto.CountUnreadPushRecordsDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.InsertRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordEntryDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordHistoryDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchByApplicationEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordByIdDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordPageByEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdatePushRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PushRecordService {

  private static final int RECORD_UPDATED_STATUS_DAY = 1;
  private static final int MAX_RECORD_UPDATED_STATUS_DAY = 90;

  private final PushRecordEntryRepository entryRepository;
  private final PushRecordRepository recordRepository;
  private final PushRecordTagRepository tagRepository;
  private final PushHistorySearchEngine searchEngine;
  private final EncryptedColumnConverter encryptedColumnConverter;
  private final PushRecordPreEncryptedRepository preEncryptedRepository;
  private final ApplicationEventPublisher eventPublisher;

  PushRecordService(
      @NonNull final PushRecordEntryRepository pushRecordEntryRepository,
      @NonNull final PushRecordRepository pushRecordRepository,
      @NonNull final PushRecordTagRepository pushRecordTagRepository,
      @NonNull final PushHistorySearchEngine pushHistorySearchEngine,
      EncryptedColumnConverter encryptedColumnConverter,
      @NonNull final PushRecordPreEncryptedRepository preEncryptedRepository,
      final ApplicationEventPublisher eventPublisher) {
    this.entryRepository = pushRecordEntryRepository;
    this.recordRepository = pushRecordRepository;
    this.tagRepository = pushRecordTagRepository;
    this.searchEngine = pushHistorySearchEngine;
    this.encryptedColumnConverter = encryptedColumnConverter;
    this.preEncryptedRepository = preEncryptedRepository;
    this.eventPublisher = eventPublisher;
  }

  private static PushRecordEntryDetailDto toDetailDto(final PushRecordEntryEntity entity) {
    return PushRecordEntryDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .entryId(entity.getId())
        .sendType(entity.getSendType())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .publishedAt(entity.getCreatedAt())
        .publishedBy(entity.getCreatedBy())
        .requestClosedAt(entity.getRequestClosedAt())
        .submitClosedAt(entity.getSubmitClosedAt())
        .scheduledAt(entity.getScheduledAt())
        .canceledAt(entity.getCanceledAt())
        .resentByRecordId(entity.getResentByRecordId())
        .resendStatus(entity.getResendStatus())
        .build();
  }

  private static PushRecordDetailDto toDetailDtoWithoutTag(final PushRecord entity) {
    return PushRecordDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .recordId(entity.getId())
        .entryId(entity.getUniqueKey().getEntryId())
        .collectorId(entity.getUniqueKey().getCollectorId())
        .recordSequence(entity.getUniqueKey().getRecordSequence())
        .alias(entity.getAlias())
        .payload(entity.getAwsPayload())
        .payloadId(entity.getPayloadId())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .locale(entity.getLocale())
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, entity.getPlatform()))
        .deviceId(entity.getDeviceId())
        .token(entity.getToken())
        .deviceUuid(entity.getDeviceUuid())
        .model(entity.getModel())
        .os(entity.getOs())
        .osVersion(entity.getOsVersion())
        .appVersion(entity.getAppVersion())
        .status(EnumUtils.getEnumIgnoreCase(PushRecordStatusType.class, entity.getStatus()))
        .awsMessageId(entity.getAwsMessageId())
        .requestedAt(entity.getRequestedAt())
        .submittedAt(entity.getSubmittedAt())
        .deliveredAt(entity.getDeliveredAt())
        .failedAt(entity.getFailedAt())
        .failedReason(entity.getFailedReason())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static PushRecordDetailDto toDetailDto(final PushRecord entity) {
    return PushRecordDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .recordId(entity.getId())
        .entryId(entity.getUniqueKey().getEntryId())
        .collectorId(entity.getUniqueKey().getCollectorId())
        .recordSequence(entity.getUniqueKey().getRecordSequence())
        .alias(entity.getAlias())
        .payload(entity.getAwsPayload())
        .payloadId(entity.getPayloadId())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .locale(entity.getLocale())
        .methodKey(entity.getMethodKey())
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, entity.getPlatform()))
        .deviceId(entity.getDeviceId())
        .token(entity.getToken())
        .deviceUuid(entity.getDeviceUuid())
        .model(entity.getModel())
        .os(entity.getOs())
        .osVersion(entity.getOsVersion())
        .appVersion(entity.getAppVersion())
        .status(EnumUtils.getEnumIgnoreCase(PushRecordStatusType.class, entity.getStatus()))
        .tags(Stream.ofNullable(entity.getTags())
            .flatMap(Set::stream)
            .map(PushRecordTagEntity::getId)
            .map(Key::getName)
            .collect(Collectors.toSet()))
        .awsMessageId(entity.getAwsMessageId())
        .requestedAt(entity.getRequestedAt())
        .submittedAt(entity.getSubmittedAt())
        .deliveredAt(entity.getDeliveredAt())
        .failedAt(entity.getFailedAt())
        .failedReason(entity.getFailedReason())
        .ableToResend(entity.getAbleToResend())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static PushRecordEntity toEntity(InsertRecordDto insertPushRecord) {
    return PushRecordEntity.builder()
        .productId(insertPushRecord.productId())
        .applicationId(insertPushRecord.applicationId())
        .uniqueKey(insertPushRecord.getUniqueKey())
        .token(insertPushRecord.token())
        .alias(insertPushRecord.alias())
        .awsMessageId(insertPushRecord.awsMessageId())
        .awsPayload(insertPushRecord.awsPayload())
        .payloadId(insertPushRecord.payloadId())
        .templateId(insertPushRecord.templateId())
        .templateName(insertPushRecord.templateName())
        .methodKey(insertPushRecord.methodKey())
        .deviceId(insertPushRecord.deviceId())
        .alias(insertPushRecord.alias())
        .platform(insertPushRecord.platform() != null ? insertPushRecord.platform().toString() : null)
        .locale(insertPushRecord.locale())
        .model(insertPushRecord.model())
        .os(insertPushRecord.os())
        .osVersion(insertPushRecord.osVersion())
        .appVersion(insertPushRecord.appVersion())
        .status(insertPushRecord.status().name())
        .requestedAt(ZonedDateTime.now())
        .submittedAt(insertPushRecord.submittedAt())
        .ableToResend(insertPushRecord.ableToResend())
        .build();
  }

  private static PushRecordEntity toEntity(CreatePushRecordDto createRecord) {
    return PushRecordEntity.builder()
        .productId(createRecord.productId())
        .applicationId(createRecord.applicationId())
        .uniqueKey(createRecord.getUniqueKey())
        .token(createRecord.token())
        .alias(createRecord.alias())
        .awsMessageId(createRecord.awsMessageId())
        .awsPayload(createRecord.payload())
        .payloadId(createRecord.payloadId())
        .templateId(createRecord.templateId())
        .templateName(createRecord.templateName())
        .methodKey(createRecord.methodKey())
        .deviceId(createRecord.deviceId())
        .alias(createRecord.alias())
        .platform(createRecord.platform() != null ? createRecord.platform().toString() : null)
        .locale(createRecord.locale())
        .model(createRecord.model())
        .os(createRecord.os())
        .osVersion(createRecord.osVersion())
        .appVersion(createRecord.appVersion())
        .status(createRecord.status().name())
        .requestedAt(ZonedDateTime.now())
        .submittedAt(createRecord.submittedAt())
        .ableToResend(createRecord.ableToResend())
        .build();
  }

  public static EventSendResult toEvent(PushRecordResult record) {
    var recordDetail = EventSendDetailDto.recordStatusChangedOf(
        record.entryId(),
        record.failedReason(),
        record.collectorId(),
        record.recordSequence());

    return EventSendDetailDto.builder()
        .eventType(EventSubscriptionType.getEventSubscriptionType(record.status()))
        .productId(record.productId())
        .applicationId(record.applicationId())
        .notificationType(NotificationType.PUSH)
        .eventTime(getPushEventTime(record))
        .recordDetail(recordDetail)
        .build();
  }

  public static EventSendResult toEvent(PushRecordResult record, ZonedDateTime timestamp) {
    var recordDetail = EventSendDetailDto.recordStatusChangedOf(
        record.entryId(),
        record.failedReason(),
        record.collectorId(),
        record.recordSequence());

    return EventSendDetailDto.builder()
        .eventType(EventSubscriptionType.getEventSubscriptionType(record.status()))
        .productId(record.productId())
        .applicationId(record.applicationId())
        .notificationType(NotificationType.PUSH)
        .eventTime(timestamp)
        .recordDetail(recordDetail)
        .build();
  }

  private static ZonedDateTime getPushEventTime(PushRecordResult record) {
    return switch (record.status()) {
      case PushRecordStatusType.REQUEST_ACCEPTED -> record.requestedAt();
      case PushRecordStatusType.REQUEST_FAILED -> record.failedAt();
      case PushRecordStatusType.REQUEST_SUBMITTED -> record.submittedAt();
      default -> null;
    };
  }

  @Transactional
  public PushRecordEntryDetailDto createRecordEntry(
      final CreatePushRecordEntryDto createPushRecord) {
    try {
      var entryEntity = PushRecordEntryEntity.builder()
          .id(createPushRecord.entryId())
          .productId(createPushRecord.productId())
          .applicationId(createPushRecord.applicationId())
          .sendType(createPushRecord.sendType())
          .templateId(createPushRecord.templateId())
          .templateName(createPushRecord.templateName())
          .submitClosedAt(createPushRecord.submitClosedAt())
          .requestClosedAt(createPushRecord.requestClosedAt())
          .scheduledAt(createPushRecord.scheduledAt())
          .resendStatus(createPushRecord.resendStatus())
          .resentByRecordId(createPushRecord.originalRecordId())
          .build();
      var insertedEntity = entryRepository.save(entryEntity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Push record entry creation failed; createPushRecord: {}", createPushRecord, e);
      throw PushException.of(
          "Failed to create push record entry; " + createPushRecord,
          ErrorType.PUSH_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto insertRecord(final InsertRecordDto insertPushRecord) {
    try {
      final var entity = toEntity(insertPushRecord);

      if (CollectionUtils.isNotEmpty(insertPushRecord.tags())) {
        final var tagEntities = insertPushRecord.tags()
            .stream()
            .map(tagName -> PushRecordTagEntity.builder()
                .id(Key.builder()
                    .applicationId(insertPushRecord.applicationId())
                    .name(tagName)
                    .build())
                .record(entity)
                .build())
            .collect(Collectors.toSet());

        entity.setTags(tagEntities);
      }

      var insertedEntity = recordRepository.save(entity);

      var result = toDetailDto(insertedEntity);
      eventPublisher.publishEvent(toEvent(result));

      return result;
    } catch (PersistenceException e) {
      log.debug("Push record insertion failed; insertPushRecord: {}", insertPushRecord, e);
      throw PushException.of(
          "Failed to insert push record; " + insertPushRecord,
          ErrorType.PUSH_RECORD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto insertHistory(final PushRecordDetailDto record) {
    try {
      final var now = ZonedDateTime.now();
      final var entity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          record.recordId(),
          record.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);
      if (Objects.isNull(entity)) {
        throw PushException.of(
            "Failed to find record; recordId: " + record.recordId(),
            ErrorType.PUSH_RECORD_LOAD_ERROR);
      }

      entity.setStatus(EnumUtils.getEnumIgnoreCase(PushRecordStatusType.class, entity.getStatus())
          .name());
      entity.setDeliveredAt(ZonedDateTime.now());
      final var updatedEntity = recordRepository.save(entity);
      final var recordSearchEntity = toDetailDto(updatedEntity).toSearchEntity();

      searchEngine.insert(recordSearchEntity);

      return toDetailDto(entity);
    } catch (IOException e) {
      throw AwsException.of(
          "Failed to insert history; " + record.recordId(),
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto updateRecordStatusAsRequestSubmitted(
      final SafeSearchRecordByIdDto safeSearch,
      final String awsMsgId,
      final String awsPayload) {
    try {
      var now = ZonedDateTime.now();
      var recordEntity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(recordEntity)) {
        log.debug(
            "Push record not found; safeSearch: {}, awsMsgId: {}, awsPayload: {}",
            safeSearch,
            awsMsgId,
            awsPayload);
        throw PushException.of(
            "Push record not found; " + safeSearch + ", " + awsMsgId,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(
          PushRecordStatusType.class,
          recordEntity.getStatus());

      if (status != PushRecordStatusType.REQUEST_ACCEPTED) {
        log.debug(
            "Cannot update status to REQUEST_SUBMITTED; safeSearch: {}, status: {}",
            safeSearch,
            status);
        throw PushException.of(
            "Not allowed to transit push record status into REQUEST_SUBMITTED; " + safeSearch +
            ", " + status, ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
      }

      recordEntity.setStatus(status.success().name());
      recordEntity.setAwsMessageId(awsMsgId);
      recordEntity.setAwsPayload(awsPayload);
      recordEntity.setSubmittedAt(ZonedDateTime.now());

      var updatedRecordEntity = recordRepository.save(recordEntity);
      var result = toDetailDto(updatedRecordEntity);
      eventPublisher.publishEvent(toEvent(result));

      return result;
    } catch (PersistenceException e) {
      log.debug("Push record status updating failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to update push record status as REQUEST_SUBMITTED; " + safeSearch,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto updateRecordStatusAsRequestFailed(
      final SafeSearchRecordByIdDto safeSearch,
      final String reason) {
    try {
      var now = ZonedDateTime.now();
      var recordEntity = recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(recordEntity)) {
        log.debug("Push record not found; safeSearch: {}, reason: {}", safeSearch, reason);
        throw PushException.of(
            "Push record not found; " + safeSearch + ", " + reason,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(
          PushRecordStatusType.class,
          recordEntity.getStatus());

      if (status != PushRecordStatusType.REQUEST_ACCEPTED) {
        log.debug("Cannot update status to REQUEST_FAILED; {}, {}", safeSearch, status);
        throw PushException.of(
            "Not allowed to transit push record status into REQUEST_FAILED; " + safeSearch + ", " +
            status,
            ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
      }

      recordEntity.setStatus(status.failure().name());
      recordEntity.setFailedAt(ZonedDateTime.now());
      recordEntity.setFailedReason(reason);

      var updatedRecordEntity = recordRepository.save(recordEntity);

      var result =toDetailDto(updatedRecordEntity);
      eventPublisher.publishEvent(toEvent(result));

      return result;
    } catch (PersistenceException e) {
      log.debug("Push record status updating failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to update push record status as REQUEST_FAILED; " + safeSearch,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushRecordEntryDetailDto> getRecordEntries(
      final SafeSearchByApplicationEntryDto safeSearch
  ) {
    try {
      var specs = SpecBuilder.builder(PushRecordEntryEntity.class)
          .ifNonNull(safeSearch.applicationId(), PushRecordEntrySpecs::equalApplicationId)
          .between(safeSearch.from(), safeSearch.to(), PushRecordEntrySpecs::betweenFromToCreatedAt)
          .ifNonNullBiDirection(safeSearch.searchKeyword(), Objects.toString(safeSearch.searchField(), null), PushRecordEntrySpecs::equalSearchKeywordBySearchField)
          .ifNonNull(safeSearch.status(), PushRecordEntrySpecs::equalStatus)
          .ifNonNull(safeSearch.sendType(), PushRecordEntrySpecs::equalSendType)
          .build();

      var entities = entryRepository.findSliceAll(specs, safeSearch.pageRequest());

      return entities.map(PushRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Push record entries loading failed; safeSearch: {}",
          safeSearch);
      throw PushException.of(
          "Failed to load push record entries; " + safeSearch,
          ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushRecordEntryDetailDto> getRecordEntries(
      final UUID applicationId,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final Pageable pageable) {
    try {
      var entryEntity = entryRepository.findByApplicationIdAndCreatedAtBetween(
          applicationId,
          from,
          to,
          pageable);

      if (Objects.isNull(entryEntity)) {
        log.debug(
            "Push record not found; applicationId: {}, pageable: {}",
            applicationId,
            pageable);
        throw PushException.of(
            "Push record not found; " + applicationId + ", " + pageable,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      return entryEntity.map(PushRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Push record entries loading failed; applicationId: {} pageable: {}",
          applicationId,
          pageable);
      throw PushException.of(
          "Failed to load push record entries; " + applicationId + ", " + pageable,
          ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushRecordDetailDto> getRecordsByEntry(
      final SafeSearchRecordPageByEntryDto safeSearch,
      final Set<String> sectors) {
    try {
      var spec = SpecBuilder.builder(PushRecordEntity.class)
          .between(safeSearch.from(), safeSearch.to(), PushRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(safeSearch.applicationId(), PushRecordSpecs::equalApplicationId)
          .ifNonNull(safeSearch.bulkRecordNumber(), PushRecordSpecs::equalBulkRecordNumber)
          .ifNonNull(safeSearch.recordEntryId(), PushRecordSpecs::equalEntryId)
          .build();

      var entities = recordRepository.findAll(spec, sectors, safeSearch.pageRequest());


      return entities.map(PushRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug("Push record bulk load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push records; " + safeSearch,
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e);
    }
  }

  public List<PushRecordHistoryDto> getRecordsByDeviceAndTags(
      final UUID applicationId,
      final UUID deviceId,
      final String query,
      final Integer page,
      final Integer size) {
    try {
      final var entities = searchEngine.search(applicationId, deviceId, query, page, size);

      return entities.stream().map(PushRecordSearchEntity::toHistoryDto).toList();
    } catch (IOException e) {
      log.debug(
          "Push record bulk load failed; applicationId: {}, deviceId: {}, query: {}, page: {}",
          applicationId,
          deviceId,
          query,
          page,
          e);
      throw PushException.of(
          "Failed to load push records; " + String.join(
              ", ",
              applicationId.toString(),
              deviceId.toString(),
              query,
              String.valueOf(page)),
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e);
    }
  }

  public List<? extends PushRecordHistoryUpdateResult> updateRecordStatusAsRead(
      final UUID applicationId,
      final UUID deviceId,
      final List<UUID> recordEntryIds) {
    try {
      final var records = recordRepository.findByDeviceIdAndUniqueKey_EntryIdInAndApplicationId(
          deviceId,
          recordEntryIds,
          applicationId);
      return searchEngine.updateAsRead(
          applicationId,
          deviceId,
          records.stream()
              .map(record -> tuples(record.getId(), record.getUniqueKey().getEntryId()))
              .collect(toMap()));
    } catch (IOException e) {
      log.debug(
          "Push record history update status failed; deviceId: {} recordEntryIds: {}",
          deviceId,
          recordEntryIds,
          e);
      throw PushException.of(
          "Failed to update history status as read; " + deviceId + ", " + recordEntryIds,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Long countUnreadRecord(final CountUnreadPushRecordsDto countUnreadPushRecord) {
    try {
      return recordRepository.countByApplicationIdAndDeviceIdAndCreatedAtBetweenAndStatus(
          countUnreadPushRecord.applicationId(),
          countUnreadPushRecord.deviceId(),
          countUnreadPushRecord.from(),
          countUnreadPushRecord.to(),
          PushRecordStatusType.DELIVERED.name());
    } catch (PersistenceException e) {
      log.debug(
          "Unread push records counting failed; countUnreadRecord: {}",
          countUnreadPushRecord,
          e);
      throw PushException.of(
          "Failed to count unread push records; " + countUnreadPushRecord,
          ErrorType.PUSH_RECORD_UNREAD_COUNTING_ERROR,
          e);
    }
  }

  @Transactional
  public List<? extends PushRecordEntryResult> createRecordEntries(
      List<CreatePushRecordEntryDto> createRecordEntries) {
    try {
      var entities = createRecordEntries.stream()
          .filter(entry -> entryRepository.findById(entry.entryId()).isEmpty())
          .map(entry -> PushRecordEntryEntity.builder()
              .id(entry.entryId())
              .productId(entry.productId())
              .applicationId(entry.applicationId())
              .requestClosedAt(entry.requestClosedAt())
              .submitClosedAt(entry.submitClosedAt())
              .scheduledAt(entry.scheduledAt())
              .sendType(entry.sendType())
              .templateId(entry.templateId())
              .templateName(entry.templateName())
              .build())
          .distinct()
          .toList();

      var insertedEntities = entryRepository.saveAll(entities);
      return insertedEntities.stream()
          .map(PushRecordService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push record entries creation failed; createRecordEntries: {}", createRecordEntries, e);
      throw PushException.of("Failed to create push record entries", ErrorType.PUSH_RECORD_ENTRIES_CREATING_ERROR, e);
    }
  }

  @Transactional
  public List<PushRecordDetailDto> insertRecords(List<InsertRecordDto> records) {
    try {
      final var entities = records.stream()
          .map(record -> {
            var entity = toEntity(record);
            if (CollectionUtils.isNotEmpty(record.tags())) {
              final var tagEntities = record.tags().stream()
                  .map(tagName -> PushRecordTagEntity.builder()
                      .id(Key.builder()
                          .applicationId(record.applicationId())
                          .name(tagName)
                          .build())
                      .record(entity)
                      .build())
                  .collect(Collectors.toSet());

              entity.setTags(tagEntities);
            }
            return entity;
          })
          .toList();


      List<PushRecordEntity> insertedEntities = recordRepository.saveAll(entities);

      return insertedEntities.stream()
          .map(PushRecordService::toDetailDto)
          .peek(record -> eventPublisher.publishEvent(toEvent(record)))
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push record insertion failed; insertPushRecords: {}", records , e);
      throw PushException.of("Failed to insert push records; " + records,
          ErrorType.PUSH_RECORDS_CREATING_ERROR, e);
    }
  }

  public PushRecordPreEncryptedEntity toEncryptedEntity(InsertRecordDto record) {
    return new PushRecordPreEncryptedEntity(toEntity(record), encryptedColumnConverter);
  }

  @Transactional
  public List<PushRecordDetailDto> createPreEncryptedRecord(
      List<PushRecordPreEncryptedEntity> entities) {
    try {
      var insertedEntities = preEncryptedRepository.saveAll(entities);

      return insertedEntities.stream()
          .map(PushRecordService::toDetailDto)
          .peek(record -> eventPublisher.publishEvent(toEvent(record)))
          .toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Push records insertion failed; insertPushRecords: {}", entities , e);
      throw PushException.of("Failed to create push records; ",
          ErrorType.PUSH_RECORDS_CREATING_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<? extends PushRecordResult> getRecords(
      final Set<String> sectors,
      final RecordPushSearchOptions searchOption,
      final PageRequest pageRequest) {
    var spec = SpecBuilder.builder(PushRecordEntity.class)
        .between(searchOption.from(), searchOption.to(), PushRecordSpecs::betweenFromToCreatedAt)
        .ifNonNull(searchOption.productId(), PushRecordSpecs::equalProductId)
        .ifNonNull(searchOption.applicationId(), PushRecordSpecs::equalApplicationId)
        .ifNonNullBiDirection(searchOption.query(), searchOption.queryTarget(), PushRecordSpecs::equalQueryByQueryTarget)
        .ifNonNull(searchOption.status(), PushRecordSpecs::equalStatus)
        .build();

    var entities = recordRepository.findAll(spec, sectors, pageRequest);

    return entities.map(PushRecordService::toDetailDtoWithoutTag);
  }

  @Transactional(readOnly = true)
  public Slice<? extends PushRecordResult> getRecordsWithZeroOffset(
      final UUID applicationId,
      final UUID recordEntryId,
      final Integer recordId,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final PageRequest pageable
  ) {
    try {
      var entities  = recordRepository.findAllByEntryIdAndApplicationIdZeroOffset(
          recordEntryId,
          applicationId,
          recordId,
          from,
          to,
          pageable
      );

      return entities.map(PushRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Push record bulk load failed; applicationId: {}, entryId: {}, from: {}, to: {}, pageable:{}",
          applicationId,
          recordEntryId,
          from,
          to,
          pageable,
          e);
      throw PushException.of(
          "Failed to load push records; " + String.join(
              ", ",
              applicationId.toString(),
              recordEntryId.toString(),
              from.toString(),
              to.toString(),
              pageable.toString()),
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e);
    }
  }

  public Slice<PushRecordDetailDto> getRecordsUsingZeroOffset(
      final UUID entryId,
      final Integer recordId,
      final PushRecordStatusType status,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final PageRequest pageRequest) {
    try {
      var entities = recordRepository.findAllByEntryIdAndStatusZeroOffset(
          entryId,
          recordId,
          status.name(),
          from,
          to,
          pageRequest);

      return entities.map(PushRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.error("Push record load failure; recordEntryId: {}, recordId: {}", entryId, recordId, e);
      throw PushException.of(
          String.format("Failed to load push recordEntryId=%s, reocordId=%s", entryId, recordId),
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e
      );
    }
  }

  public int updatePushRecordStatus(
      final Integer recordId,
      final PushRecordStatusType beforeStatus,
      final PushRecordStatusType afterStatus) {
    try {
      return recordRepository.updateStatusByEntryId(recordId, beforeStatus.name(), afterStatus.name());
    } catch (PersistenceException e) {
      log.error("Updating Push record status failure; recordId: {}, beforeStatus: {}, afterStatus: {}", recordId, beforeStatus, afterStatus, e);
      throw PushException.of(
          String.format("Failed to update push status. recordid=%s", recordId),
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public PushRecordDetailDto getRecord(
      final SingleRecordSearchOptions searchOption,
      final Set<String> sectors
  ) {
    try {
      var specs = SpecBuilder.builder(PushRecordEntity.class)
          .between(searchOption.from(), searchOption.to(), PushRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), PushRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.recordNumber(), PushRecordSpecs::equalId)
          .build();
      var entity = recordRepository.findOne(specs, sectors);

      return toDetailDto(entity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Push record loading failed; searchOption: {}", searchOption, e);
      throw PushException.of(
          "Failed to load push record; " + searchOption,
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordResult updateRecordStatusSendResult(UpdateRecordStatusDto statusDto) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndCreatedAtBetween(
          statusDto.recordId(),
          statusDto.entryId(),
          now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY),
          now
      );

      if (entity == null) {
        log.debug("push record not found; updateRecordStatusDto: {}", statusDto);
        throw PushException.of(
            "Push record not found; " + statusDto,
            ErrorType.PUSH_RECORD_LOAD_ERROR
        );
      }

      entity.setAwsMessageId(statusDto.awsMessageId());
      entity.setSubmittedAt(statusDto.timestamp());
      entity.setStatus(statusDto.status().name());
      entity.setAbleToResend(statusDto.ableToResend());

      if (statusDto.status() == PushRecordStatusType.REQUEST_FAILED) {
        entity.setFailedAt(statusDto.timestamp());
        entity.setFailedReason(statusDto.failedReason());
      }

      var updatedRecord = recordRepository.save(entity);

      var result = toDetailDto(updatedRecord);
      eventPublisher.publishEvent(toEvent(result, statusDto.timestamp()));

      return result;
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Failed to update push record status; updateRecordStatusDto: {}", statusDto);
      throw PushException.of(
          "Failed to update push record status; " + statusDto,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public PushRecordEntryResult getEntry(SafeSearchBySingleRecordEntryDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = entryRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordEntryId(),
          safeSearch.applicationId(),
          now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY),
          now
      );

      if (entity == null) {
        throw PushException.of(
            "Cannot find Push record entry of given id; " + safeSearch.recordEntryId(),
            ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Push record entry loading failed; safesearch={}", safeSearch, e);
      throw PushException.of(
          "Failed to load Push record entry, " + safeSearch,
          ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional
  public PushRecordEntryResult updateEntry(
      UpdatePushRecordEntryClosedAtDto updateDto) {
    try {
      var entity = entryRepository.findById(updateDto.entryId())
          .orElseThrow(() -> PushException.of(ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR.getMessage(),
              ErrorType.PUSH_RECORD_ENTRY_LOAD_ERROR));

      if (updateDto.requestClosedAt() != null) {
        entity.setRequestClosedAt(updateDto.requestClosedAt());
      }

      if (updateDto.submitClosedAt() != null) {
        entity.setSubmitClosedAt(updateDto.submitClosedAt());
      }

      entity.setCanceledAt(updateDto.canceledAt());

      var updateEntity = entryRepository.save(entity);
      return toDetailDto(updateEntity);
    } catch (PersistenceException e) {
      log.debug("Push record entry update failed; entryId: {}", updateDto.entryId(), e);
      throw PushException.of(
          "Failed to update Push record entry;",
          ErrorType.PUSH_RECORD_ENTRY_UPDATING_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public List<PushRecordStats> getRecordStats(
      final UUID applicationId,
      final UUID recordEntryId) {
    try {
      var now = ZonedDateTime.now();
      var list = recordRepository.findStatusCountByEntryId(applicationId, recordEntryId, now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY), now);

      return list.stream()
          .map(it -> PushRecordStats.builder()
                  .status(PushRecordStatusType.valueOf(it.getStatus()))
                  .count(it.getCount())
                  .build())
          .toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Push record loading failed; applicationId: {}, entryId={}", applicationId, recordEntryId, e);
      throw PushException.of(
          "Failed to load push record; " + applicationId + ", " + recordEntryId,
          ErrorType.PUSH_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto createRecord(CreatePushRecordDto createRecord) {
    try {
      final var entity = toEntity(createRecord);

      var insertedEntity = recordRepository.save(entity);

      var record = toDetailDto(insertedEntity);
      eventPublisher.publishEvent(toEvent(record));

      return record;
    } catch (PersistenceException e) {
      log.debug("Push record creation failed; createPushRecordDto: {}", createRecord, e);
      throw PushException.of(
          "Failed to create push record ; " + createRecord,
          ErrorType.PUSH_RECORD_CREATING_ERROR,
          e);
      }
    }

}
