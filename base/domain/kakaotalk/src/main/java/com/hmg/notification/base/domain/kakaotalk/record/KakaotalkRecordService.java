package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.record.KakaotalkRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordButtonDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordEntryDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordEntryDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordExtra;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.SafeSearchRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.UpdateKakaotalkRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecord;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntitySimple;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntitySimpleImpl;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntryEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import java.text.MessageFormat;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class KakaotalkRecordService {

  private static final int RECORD_UPDATED_STATUS_DAY = 1;
  private static final int RECORD_UPDATED_STATUS_MONTH = 3;
  private static final String NHN_DELIVERY_SUCCESS_CODE = "1000";

  private final KakaotalkRecordEntryRepository entryRepository;
  private final KakaotalkRecordRepository recordRepository;
  private final KakaotalkRecordButtonRepository buttonRepository;
  private final KakaotalkRecordRepresentLinkRepository representLinkRepository;
  private final KakaotalkRecordPreEncryptedEntityRepository preEncryptedEntityRepository;

  public KakaotalkRecordService(
      @NonNull final KakaotalkRecordEntryRepository kakaotalkRecordEntryRepository,
      @NonNull final KakaotalkRecordRepository recordRepository,
      @NonNull final KakaotalkRecordButtonRepository buttonRepository,
      @NonNull final KakaotalkRecordRepresentLinkRepository representLinkRepository,
      @NonNull final KakaotalkRecordPreEncryptedEntityRepository preEncryptedEntityRepository) {
    this.entryRepository = kakaotalkRecordEntryRepository;
    this.recordRepository = recordRepository;
    this.buttonRepository = buttonRepository;
    this.representLinkRepository = representLinkRepository;
    this.preEncryptedEntityRepository = preEncryptedEntityRepository;
  }


  @Transactional
  public KakaotalkRecordEntryDetailDto createEntry(
      UUID applicationId,
      UUID productId,
      SendType sendType) {
    try {
      var entity = KakaotalkRecordEntryEntity.of(
          applicationId,
          productId,
          sendType,
          ZonedDateTime.now(),
          null);
      var insertedEntity = entryRepository.save(entity);
      return insertedEntity.toDetailDto();
    } catch (PersistenceException e) {
      log.debug("Kakaotalk record entry creation failed; applicationId: {}", applicationId, e);
      throw KakaotalkException.of(
          "Kakaotalk record entry creation failed; applicationId: {}" + applicationId,
          ErrorType.KAKAOTALK_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<KakaotalkRecordEntryDetailDto> createEntry(List<CreateKakaotalkRecordEntryDto> createRecordEntries) {
    try {
      var entities = createRecordEntries.stream()
          .filter(entry -> entryRepository.findById(entry.entryId()).isEmpty())
          .map(createRecordEntry -> KakaotalkRecordEntryEntity.of(
              createRecordEntry.entryId(),
              createRecordEntry.applicationId(),
              createRecordEntry.productId(),
              createRecordEntry.sendType(),
              createRecordEntry.publishedAt(),
              null,
              createRecordEntry.requestClosedAt(),
              createRecordEntry.submitClosedAt()))
          .distinct()
          .toList();

      var insertedEntities = entryRepository.saveAll(entities);
      return insertedEntities.stream().map(KakaotalkRecordEntryEntity::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk record entries creation failed; createRecordEntries: {}",
          createRecordEntries,
          e);
      throw KakaotalkException.of(
          "Failed to create kakaotalk record entries;",
          ErrorType.KAKAOTALK_RECORD_ENTRIES_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkRecordEntryDetailDto updateRecordEntry(UpdateKakaotalkRecordEntryClosedAtDto updateRecordEntry) {
    try {
      var entity = entryRepository.findById(updateRecordEntry.entryId()).orElse(null);

      if (entity == null) {
        throw KakaotalkException.of(ErrorType.KAKAOTALK_RECORD_ENTRY_LOAD_ERROR.getMessage(), ErrorType.KAKAOTALK_RECORD_ENTRY_LOAD_ERROR);
      }

      if (updateRecordEntry.requestClosedAt() != null) {
        entity.setRequestClosedAt(updateRecordEntry.requestClosedAt());
      }
      if (updateRecordEntry.submitClosedAt() != null) {
        entity.setSubmitClosedAt(updateRecordEntry.submitClosedAt());
      }
      var updatedEntity = entryRepository.save(entity);
      return updatedEntity.toDetailDto();
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk record entry update failed; entryId: {}",
          updateRecordEntry.entryId(),
          e);
      throw KakaotalkException.of(
          "Failed to update email record entry;",
          ErrorType.KAKAOTALK_RECORD_ENTRY_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkRecordDetailDto createRecord(
      CreateKakaotalkRecordDto createRecord,
      List<CreateKakaotalkRecordButtonDto> createRecordButtons,
      CreateKakaotalkRecordRepresentLinkDto createRecordRepresentLink) {
    try {
      var insertedRepresentLink = createRecordRepresentLink == null ?
          null :
          representLinkRepository.save(createRecordRepresentLink.toEntity());

      var record = createRecord.toEntity();
      record.setRepresentLink(insertedRepresentLink);
      record.setRequestedAt(ZonedDateTime.now());
      var insertedRecord = recordRepository.save(record);

      var buttons = Stream.ofNullable(createRecordButtons)
          .flatMap(Collection::stream)
          .map(CreateKakaotalkRecordButtonDto::toEntity)
          .peek(button -> button.setRecordId(insertedRecord.getId()))
          .toList();
      var insertedButtons = buttonRepository.saveAll(buttons);

      insertedRecord.setButtons(insertedButtons);
      return insertedRecord.toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Failed to create record; record={} buttons={} representLink={}",
          createRecord,
          createRecordButtons,
          createRecordRepresentLink,
          e);
      throw KakaotalkException.of(
          "Failed to create record; " + createRecord + createRecordButtons +
              createRecordRepresentLink, ErrorType.KAKAOTALK_RECORD_CREATING_ERROR);
    }
  }

  @Transactional
  public List<KakaotalkRecordDetailDto> createRecord(List<CreateKakaotalkRecordDto> createRecords) {
    try {
      var now = ZonedDateTime.now();
      var records = createRecords.stream()
          .map(CreateKakaotalkRecordDto::toEntityWithState)
          .peek(record -> record.setRequestedAt(now))
          .toList();

      var representLinks = records.stream()
          .map(KakaotalkRecord::getRepresentLink)
          .filter(Objects::nonNull)
          .toList();
      if (!CollectionUtils.isEmpty(representLinks)) {
        representLinkRepository.saveAll(representLinks);
      }
      var insertedRecords = recordRepository.saveAll(records);

      var buttons = insertedRecords.stream()
          .flatMap(insertedRecord -> insertedRecord.getButtons()
              .stream()
              .peek(button -> button.setRecordId(insertedRecord.getId())))
          .toList();
      buttonRepository.saveAll(buttons);
      return insertedRecords.stream().map(KakaotalkRecordEntity::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Kakaotalk records creation failure; createRecords: {}", createRecords, e);
      throw KakaotalkException.of(
          "Failed to create kakaotalk records; ",
          ErrorType.KAKAOTALK_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<KakaotalkRecordDetailDto> createPreEncryptedRecord(List<KakaotalkRecordPreEncryptedEntity> entities) {
    try {
      representLinkRepository.saveAll(entities.stream()
          .map(KakaotalkRecord::getRepresentLink)
          .toList());
      var insertedRecords = preEncryptedEntityRepository.saveAll(entities);

      var buttons = insertedRecords.stream()
          .flatMap(insertedRecord -> insertedRecord.getButtons()
              .stream()
              .peek(button -> button.setRecordId(insertedRecord.getId())))
          .toList();
      buttonRepository.saveAll(buttons);
      return insertedRecords.stream().map(KakaotalkRecordPreEncryptedEntity::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Kakaotalk records creation failure; records: {}", entities, e);
      throw KakaotalkException.of(
          "Failed to create kakaotalk records; ",
          ErrorType.KAKAOTALK_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkRecordDetailDto updateRecordStatusToNextSuccess(
      final SafeSearchRecordDto safeSearch,
      final KakaotalkRecordStatusType targetStatus,
      final KakaotalkRecordExtra extra) {
    var entity = getRecordEntity(
        safeSearch.applicationId(),
        safeSearch.recordEntryId(),
        safeSearch.recordId());
    if (Objects.isNull(entity)) {
      log.debug(
          "Kakaotalk record not found; safeSearch={}, targetStatus={}, extra={}",
          safeSearch,
          targetStatus,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Failed to load kakaotalk record; safeSearch={0}, targetStatus={1}, extra={2}",
              safeSearch,
              targetStatus,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
    }

    var status = entity.getStatus();
    var nextStatus = entity.getStatus().success();
    if (nextStatus != targetStatus) {
      log.debug(
          "Not allowed to transit kakaotalk record status {} to {} as success. safeSearch={}, extra={}",
          status,
          targetStatus,
          safeSearch,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Not allowed to transit kakaotalk record status {0} to {1} as success; safeSearch={2}, extra={3}",
              status,
              targetStatus,
              safeSearch,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
    }

    entity.setStatus(targetStatus);
    if (extra != null) {
      entity.setExtraFields(extra);
    }

    try {
      return recordRepository.save(entity).toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record status updating failed; safeSearch={}, targetStatus={}, extra={}",
          safeSearch,
          targetStatus,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Failed to update Kakaotalk record entity status; safeSearch={0}, targetStatus={1}, extra={2}",
              safeSearch,
              targetStatus,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public KakaotalkRecordDetailDto updateRecordStatusToNextFailure(
      final SafeSearchRecordDto safeSearch,
      final KakaotalkRecordStatusType targetStatus,
      final KakaotalkRecordExtra extra) {
    var entity = getRecordEntity(
        safeSearch.applicationId(),
        safeSearch.recordEntryId(),
        safeSearch.recordId());

    if (Objects.isNull(entity)) {
      log.debug(
          "Kakaotalk record not found; safeSearch={}, targetStatus={}, extra={}",
          safeSearch,
          targetStatus,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Failed to load kakaotalk record; safeSearch={0}, targetStatus={1}, extra={2}",
              safeSearch,
              targetStatus,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
    }

    var status = entity.getStatus();
    var nextStatus = entity.getStatus().failure();
    if (nextStatus != targetStatus) {
      log.debug(
          "Not allowed to transit kakaotalk record status {} to {} as failure. safeSearch={}, extra={}",
          status,
          targetStatus,
          safeSearch,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Not allowed to transit kakaotalk record status {0} to {1} as failure; safeSearch={2}, extra={3}",
              status,
              targetStatus,
              safeSearch,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
    }

    entity.setStatus(targetStatus);
    if (extra != null) {
      entity.setExtraFields(extra);
    }

    try {
      return recordRepository.save(entity).toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record status updating failed; safeSearch={}, targetStatus={}, extra={}",
          safeSearch,
          targetStatus,
          extra);
      throw KakaotalkException.of(
          MessageFormat.format(
              "Failed to update Kakaotalk record entity status; safeSearch={0}, targetStatus={1}, extra={2}",
              safeSearch,
              targetStatus,
              extra), ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public KakaotalkRecordDetailDto updateRecordDeliveredResult(
      final String requestId,
      final Long recipientSeq,
      final String resultCode,
      final String failedReason,
      final ZonedDateTime timestamp) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(
          requestId,
          recipientSeq,
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.warn("Kakaotalk record not found; requestId: {}, recipientSeq: {}", requestId, recipientSeq);
        throw KakaotalkException.of(
            String.format("Kakaotalk record not found; requestId: %s, recipientSeq: %s", requestId, recipientSeq),
            ErrorType.KAKAOTALK_RECORD_LOAD_ERROR);
      }

      var status = entity.getStatus();

      if (status != KakaotalkRecordStatusType.REQUEST_SUBMITTED) {
        log.debug("Cannot update status to DELIVERED; requestId: {}, recipientSeq: {}", requestId, recipientSeq);
        throw KakaotalkException.of(
            String.format("Not allowed to transit Kakaotalk status into DELIVERED; requestId: %s, recipientSeq: %s, status: %s", requestId, recipientSeq, status),
            ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
      }

      if (StringUtils.equals(NHN_DELIVERY_SUCCESS_CODE, resultCode)) {
        entity.setStatus(status.success());
        entity.setDeliveredAt(timestamp);
        entity.setCspResultCode(resultCode);
      } else {
        entity.setStatus(status.failure());
        entity.setFailedReason(failedReason);
        entity.setFailedAt(timestamp);
        entity.setCspResultCode(resultCode);
      }

      var updatedRecord = recordRepository.save(entity);

      return updatedRecord.toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.warn("Kakaotalk record status updating to DELIVERED failed; safeSearch; requestId: {}, recipientSeq: {}", requestId, recipientSeq);
      throw KakaotalkException.of(
          String.format("Failed to update Kakaotalk record status as DELIVERED; requestId: %s, recipientSeq: %s", requestId, recipientSeq),
          ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<KakaotalkRecordEntryResult> getRecordEntryPage(
      UUID applicationId,
      ZonedDateTime from,
      ZonedDateTime to,
      PageRequest pageRequest) {
    try {
      var entities = entryRepository.findByApplicationIdAndCreatedAtBetween(
          applicationId,
          from,
          to,
          pageRequest);

      return entities.map(KakaotalkRecordEntryEntity::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk record entry page loading failed; applicationId: {}, pageRequest: {}",
          applicationId,
          pageRequest,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record entry page; " + applicationId + ", " + pageRequest,
          ErrorType.KAKAOTALK_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }


  @Transactional(readOnly = true)
  public KakaotalkRecordEntryResult getEntry(UUID applicationId, UUID entryId) {
    try {
      var entry = entryRepository.findByIdAndApplicationId(entryId, applicationId);
      return entry.toDetailDto();
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk record entry loading failed; applicationId: {}, entryId: {}",
          applicationId,
          entryId,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record entry; " + applicationId + ", " + entryId,
          ErrorType.KAKAOTALK_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<KakaotalkRecordResult> getRecordPage(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to,
      PageRequest pageRequest) {
    try {
      var entities = recordRepository.findAllByApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(applicationId,
          entryId,
          from,
          to,
          pageRequest);

      return entities.map(KakaotalkRecordEntity::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record page loading failed; applicationId: {}, pageRequest: {}",
          applicationId,
          pageRequest,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record page; " + applicationId + ", " + pageRequest,
          ErrorType.KAKAOTALK_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public KakaotalkRecordResult getRecord(
      SingleRecordSearchOptions searchOption,
      Set<String> sectors,
      UUID productId) {
    try {
      var spec = SpecBuilder.builder(KakaotalkRecordEntity.class)
          .between(searchOption.from(), searchOption.to(), KakaotalkRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), KakaotalkRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.recordNumber(), KakaotalkRecordSpecs::equalId)
          .ifNonNull(productId, KakaotalkRecordSpecs::equalProductId)
          .build();
      var entity = recordRepository.findOne(spec, sectors);

      return entity.toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record loading failed; searchOption: {}",
          searchOption,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record; " + searchOption,
          ErrorType.KAKAOTALK_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public KakaotalkRecordResult getRecord(
      UUID productId,
      UUID entryId,
      Integer recordId) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndProductIdAndUniqueKey_EntryIdAndCreatedAtBetween(recordId,
          productId,
          entryId,
          now.minusMonths(RECORD_UPDATED_STATUS_MONTH),
          now);

      return entity.toDetailDto();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record loading failed; productId: {}, entryId: {}, recordId: {}",
          productId,
          entryId,
          recordId,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record; " + productId + ", " + entryId + ", " + recordId,
          ErrorType.KAKAOTALK_RECORD_LOAD_ERROR,
          e);
    }
  }

  private KakaotalkRecordEntity getRecordEntity(
      UUID applicationId,
      UUID entryId,
      Integer recordId) {
    try {
      var now = ZonedDateTime.now();
      return recordRepository.findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(recordId,
          applicationId,
          entryId,
          now.minusMonths(RECORD_UPDATED_STATUS_MONTH),
          now);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record loading failed; applicationId: {}, entryId: {}, recordId: {}",
          applicationId,
          entryId,
          recordId,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record; " + applicationId + ", " + entryId + ", " + recordId,
          ErrorType.KAKAOTALK_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<? extends KakaotalkRecordResult> getRecords(
      UUID productId,
      Set<String> sectors,
      KakaotalkRecordSearchOptions searchOption,
      PageRequest pageRequest) {
    try {

      var spec = SpecBuilder.builder(KakaotalkRecordEntitySimpleImpl.class)
          .ifNonNull(productId, KakaotalkSpecs::equalProductId)
          .between(searchOption.from(), searchOption.to(), KakaotalkSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), KakaotalkSpecs::equalEntryId)
          .ifNonNull(searchOption.sender(), KakaotalkSpecs::equalChannelId)
          .ifNonNull(searchOption.recipient(), KakaotalkSpecs::equalRecipientNumber)
          .ifNonNull(searchOption.status(), KakaotalkSpecs::equalStatus)
          .ifNonNull(searchOption.templateId(), KakaotalkSpecs::equalTemplateId)
          .ifNonNull(searchOption.templateName(), KakaotalkSpecs::equalTemplateName)
          .build();

      var entities = recordRepository.findAll(spec, sectors, pageRequest);

      return entities.map(KakaotalkRecordEntitySimple::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Kakaotalk record loading failed; productId: {}, searchOption: {}",
          productId,
          searchOption,
          e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk record; " + productId + ", " + searchOption,
          ErrorType.KAKAOTALK_RECORD_LOAD_ERROR,
          e);
    }
  }
}
