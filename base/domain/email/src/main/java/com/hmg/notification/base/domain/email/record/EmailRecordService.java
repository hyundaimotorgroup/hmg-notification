package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceSubType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesComplaintFeedbackType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.record.EmailRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.domain.email.record.model.EmailRecordStatsEntity;
import com.hmg.notification.base.domain.email.record.model.dto.CreateEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordAttachmentDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordEntryDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordStats;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByApplicationDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByMessage;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByProductDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByProductRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateEmailRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class EmailRecordService {

  private static final int RECORD_RETRY_MONTHS = 3;
  private static final int RECORD_UPDATED_STATUS_DAY = 1;
  private static final int MAX_RECORD_UPDATED_STATUS_DAY = 90;
  private static final int RECORD_UPDATED_STATUS_MONTH = 1;

  private final EmailRecordEntryRepository entryRepository;
  private final EmailRecordRepository recordRepository;
  private final EmailRecordPreEncryptedRepository preEncryptedRecordRepository;
  private final EmailRecordAttachmentRepository attachmentRepository;
  private final EncryptedColumnConverter encryptedColumnConverter;

  EmailRecordService(
      @NonNull final EmailRecordEntryRepository emailRecordEntryRepository,
      @NonNull final EmailRecordRepository emailRecordRepository,
      @NonNull final EmailRecordPreEncryptedRepository preEncryptedRecordRepository,
      @NonNull final EmailRecordAttachmentRepository emailRecordAttachmentRepository,
      @NonNull final EncryptedColumnConverter encryptedColumnConverter) {
    this.entryRepository = emailRecordEntryRepository;
    this.recordRepository = emailRecordRepository;
    this.preEncryptedRecordRepository = preEncryptedRecordRepository;
    this.attachmentRepository = emailRecordAttachmentRepository;
    this.encryptedColumnConverter = encryptedColumnConverter;
  }

  private static EmailRecordEntryDetailDto toDetailDto(final EmailRecordEntryEntity entity) {
    return EmailRecordEntryDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .sendType(entity.getSendType())
        .entryId(entity.getId())
        .senderEmail(entity.getSenderEmail())
        .templateId(entity.getTemplateId())
        .templateName(entity.getTemplateName())
        .resendStatus(entity.getResendStatus())
        .resentByRecordId(entity.getResentByRecordId())
        .publishedAt(entity.getPublishedAt())
        .requestClosedAt(entity.getRequestClosedAt())
        .submitClosedAt(entity.getSubmitClosedAt())
        .canceledAt(entity.getCanceledAt())
        .scheduledAt(entity.getScheduledAt())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static EmailRecordAttachmentDetailDto toDetailDto(
      final EmailRecordAttachmentEntity entity) {
    return EmailRecordAttachmentDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .entryId(entity.getRecordEntryId())
        .recordId(entity.getRecordId())
        .templateId(entity.getTemplateId())
        .payloadId(entity.getPayloadId())
        .attachmentId(entity.getId())
        .filename(entity.getFilename())
        .location(entity.getLocation())
        .size(entity.getSize())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static EmailRecordDetailDto toDetailDto(final EmailRecord recordEntity) {
    return EmailRecordDetailDto.builder()
        .productId(recordEntity.getProductId())
        .applicationId(recordEntity.getApplicationId())
        .entryId(recordEntity.getUniqueKey().getEntryId())
        .recordId(recordEntity.getId())
        .collectorId(recordEntity.getUniqueKey().getCollectorId())
        .recordSequence(recordEntity.getUniqueKey().getRecordSequence())
        .templateId(recordEntity.getTemplateId())
        .payloadId(recordEntity.getPayloadId())
        .templateName(recordEntity.getTemplateName())
        .fromEmail(recordEntity.getSenderEmail())
        .fromName(recordEntity.getSenderName())
        .toEmail(recordEntity.getRecipientEmail())
        .toName(recordEntity.getRecipientName())
        .subject(recordEntity.getSubject())
        .text(recordEntity.getText())
        .html(recordEntity.getHtml())
        .locale(recordEntity.getLocale())
        .attachments(
            Stream.ofNullable(recordEntity.getAttachments())
                .flatMap(Collection::stream)
                .map(EmailRecordService::toDetailDto)
                .toList()
        )
        .deliveryType(EnumUtils.getEnumIgnoreCase(
            EmailDeliveryType.class,
            recordEntity.getDeliveryType()))
        .status(EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, recordEntity.getStatus()))
        .eventType(recordEntity.getEventType())
//        .awsMessageId(recordEntity.getAwsMessageId()).attachments(
//            Stream.ofNullable(recordEntity.getAttachments().flatMap(List::stream)
//                .map(EmailRecordService::toDetailDto).toList())
        .bulkRecordNumber(recordEntity.getUniqueKey().getCollectorId() != null ?
            Long.valueOf(String.format(
                "%d%d",
                recordEntity.getUniqueKey().getCollectorId(),
                recordEntity.getUniqueKey().getRecordSequence())) : null)
        .requestedAt(recordEntity.getRequestedAt())
        .submittedAt(recordEntity.getSubmittedAt())
        .deliveredAt(recordEntity.getDeliveredAt())
        .openedAt(recordEntity.getOpenedAt())
        .failedAt(recordEntity.getFailedAt())
        .resultCode(recordEntity.getCspResultCode())
        .failedReason(recordEntity.getFailedReason())
        .primaryDeliveryFailedType(recordEntity.getPrimaryDeliveryFailedType())
        .secondaryDeliveryFailedType(recordEntity.getSecondaryDeliveryFailedType())
        .ableToResend(recordEntity.getAbleToResend())
        .createdAt(recordEntity.getCreatedAt())
        .createdBy(recordEntity.getCreatedBy())
        .updatedAt(recordEntity.getUpdatedAt())
        .updatedBy(recordEntity.getUpdatedBy())
        .build();
  }

  private static EmailRecordDetailDto toDetailDto(
      final EmailRecordEntity recordEntity,
      final List<EmailRecordAttachmentEntity> attachmentEntity) {
    return EmailRecordDetailDto.builder()
        .applicationId(recordEntity.getApplicationId())
        .entryId(recordEntity.getUniqueKey().getEntryId())
        .recordId(recordEntity.getId())
        .templateId(recordEntity.getTemplateId())
        .payloadId(recordEntity.getPayloadId())
        .fromEmail(recordEntity.getSenderEmail())
        .fromName(recordEntity.getSenderName())
        .toEmail(recordEntity.getRecipientEmail())
        .toName(recordEntity.getRecipientName())
        .subject(recordEntity.getSubject())
        .text(recordEntity.getText())
        .html(recordEntity.getHtml())
        .status(EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, recordEntity.getStatus()))
        .awsMessageId(recordEntity.getAwsMessageId())
        .attachments(Stream.ofNullable(attachmentEntity)
            .flatMap(List::stream)
            .map(EmailRecordService::toDetailDto)
            .toList())
        .requestedAt(recordEntity.getRequestedAt())
        .submittedAt(recordEntity.getSubmittedAt())
        .deliveredAt(recordEntity.getDeliveredAt())
        .locale(recordEntity.getLocale())
        .ableToResend(recordEntity.getAbleToResend())
        .failedAt(recordEntity.getFailedAt())
        .failedReason(recordEntity.getFailedReason())
        .createdAt(recordEntity.getCreatedAt())
        .createdBy(recordEntity.getCreatedBy())
        .updatedAt(recordEntity.getUpdatedAt())
        .updatedBy(recordEntity.getUpdatedBy())
        .build();
  }

  public static EmailRecordEntity toEntity(final CreateRecordDto createRecord) {
    return EmailRecordEntity.builder()
        .productId(createRecord.productId())
        .applicationId(createRecord.applicationId())
        .uniqueKey(createRecord.getUniqueKey())
        .templateName(createRecord.templateName())
        .templateId(createRecord.templateId())
        .payloadId(createRecord.payloadId())
        .senderEmail(createRecord.fromEmail())
        .senderName(createRecord.fromName())
        .recipientEmail(createRecord.toEmail())
        .recipientName(createRecord.toName())
        .subject(createRecord.subject())
        .text(createRecord.text())
        .html(createRecord.html())
        .locale(createRecord.locale())
        .deliveryType(createRecord.deliveryType().toString())
//        .attachments(createRecord.attachments())  // TODO template attachments
        .status(createRecord.status().toString())
        .requestedAt(createRecord.requestedAt())
        .awsMessageId(createRecord.awsMessageId())
        .submittedAt(createRecord.submittedAt())
        .failedReason(createRecord.failedReason())
        .failedAt(createRecord.failedAt())
        .ableToResend(createRecord.ableToResend())
        .build();
  }

  private static EmailRecordStats toDto(final EmailRecordStatsEntity entity) {
    return EmailRecordStats.builder()
        .status(EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus()))
        .count(entity.getCount())
        .build();
  }

  public EmailRecordPreEncryptedEntity toEncryptedEntity(final CreateRecordDto createRecord) {
    return new EmailRecordPreEncryptedEntity(toEntity(createRecord), encryptedColumnConverter);
  }

  @Transactional
  public EmailRecordEntryDetailDto createRecordEntry(
      final UUID productId,
      final UUID applicationId,
      final String senderEmail,
      final UUID templateId,
      final String templateName,
      final SendType sendType) {
    try {
      var entity = EmailRecordEntryEntity.builder()
          .productId(productId)
          .applicationId(applicationId)
          .senderEmail(senderEmail)
          .templateId(templateId)
          .templateName(templateName)
          .publishedAt(ZonedDateTime.now())
          .sendType(sendType)
          .build();

      var insertedEntity = entryRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Email record entry creation failed; applicationId: {}", applicationId, e);
      throw EmailException.of(
          "Failed to create email record entry; " + applicationId,
          ErrorType.EMAIL_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<EmailRecordEntryDetailDto> createRecordEntry(
      List<CreateEmailRecordEntryDto> createRecordEntries) {
    try {
      var entities = createRecordEntries.stream()
          .filter(entry -> entryRepository.findById(entry.entryId()).isEmpty())
          .map(createRecordEntry ->
              EmailRecordEntryEntity.builder()
                  .id(createRecordEntry.entryId())
                  .productId(createRecordEntry.productId())
                  .applicationId(createRecordEntry.applicationId())
                  .sendType(createRecordEntry.sendType())
                  .senderEmail(createRecordEntry.senderEmail())
                  .templateId(createRecordEntry.templateId())
                  .templateName(createRecordEntry.templateName())
                  .publishedAt(createRecordEntry.publishedAt())
                  .requestClosedAt(createRecordEntry.requestClosedAt())
                  .submitClosedAt(createRecordEntry.submitClosedAt())
                  .scheduledAt(createRecordEntry.scheduledAt())
                  .resentByRecordId(createRecordEntry.originalEntryId())
                  .build())
          .distinct()
          .toList();

      var insertedEntities = entryRepository.saveAll(entities);

      return insertedEntities.stream().map(EmailRecordService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug(
          "Email record entries creation failed; createRecordEntries: {}",
          createRecordEntries,
          e);
      throw EmailException.of(
          "Failed to create email record entries;",
          ErrorType.EMAIL_RECORD_ENTRIES_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordEntryDetailDto createRecordEntryWithEntryId(
      CreateEmailRecordEntryDto createRecordEntry) {
    try {
      var entity = EmailRecordEntryEntity.builder()
          .id(createRecordEntry.entryId())
          .productId(createRecordEntry.productId())
          .applicationId(createRecordEntry.applicationId())
          .sendType(createRecordEntry.sendType())
          .senderEmail(createRecordEntry.senderEmail())
          .templateId(createRecordEntry.templateId())
          .templateName(createRecordEntry.templateName())
          .publishedAt(createRecordEntry.publishedAt())
          .requestClosedAt(createRecordEntry.requestClosedAt())
          .submitClosedAt(createRecordEntry.submitClosedAt())
          .resentByRecordId(createRecordEntry.originalEntryId())
          .resendStatus(createRecordEntry.resendStatus())
          .scheduledAt(createRecordEntry.scheduledAt())
          .build();

      var insertedEntity = entryRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Email record entries creation failed; createRecordEntry: {}",
          createRecordEntry,
          e);
      throw EmailException.of(
          "Failed to create email record entry;",
          ErrorType.EMAIL_RECORD_ENTRY_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordEntryDetailDto updateRecordEntry(UpdateEmailRecordEntryClosedAtDto updateRecordEntry) {
    try {
      var entity = entryRepository.findById(updateRecordEntry.entryId()).orElse(null);

      if (entity == null) {
        throw EmailException.of(ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR.getMessage(), ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR);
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
      log.debug("Email record entry update failed; entryId: {}", updateRecordEntry.entryId(), e);
      throw EmailException.of(
          "Failed to update email record entry;",
          ErrorType.EMAIL_RECORD_ENTRY_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto createRecord(final CreateRecordDto createRecord) {
    try {

      var recordEntity = EmailRecordEntity.builder()
          .productId(createRecord.productId())
          .applicationId(createRecord.applicationId())
          .templateName(createRecord.templateName())
          .uniqueKey(createRecord.getUniqueKey())
          .senderEmail(createRecord.fromEmail())
          .senderName(createRecord.fromName())
          .recipientEmail(createRecord.toEmail())
          .recipientName(createRecord.toName())
          .subject(createRecord.subject())
          .text(createRecord.text())
          .deliveryType(createRecord.deliveryType().name())
          .html(createRecord.html())
          .status(EmailRecordStatusType.REQUEST_ACCEPTED.name())
          .templateId(createRecord.templateId())
          .payloadId(createRecord.payloadId())
          .requestedAt(ZonedDateTime.now())
          .build();

      var insertedEntity = recordRepository.save(recordEntity);

      var attachmentEntities = new ArrayList<EmailRecordAttachmentEntity>();
      if (createRecord.attachments() != null) {
        for (var attachment : createRecord.attachments()) {
          var attachmentEntity = EmailRecordAttachmentEntity.builder()
              .productId(createRecord.productId())
              .applicationId(createRecord.applicationId())
              .recordEntryId(createRecord.entryId())
              .templateId(createRecord.templateId())
              .payloadId(createRecord.payloadId())
              .recordId(insertedEntity.getId())
              .filename(attachment.filename())
              .location(attachment.location())
              .size(attachment.size())
              .content(attachment.content())
              .build();
          attachmentEntities.add(attachmentEntity);
        }
      }
      if (createRecord.contents() != null) {
        for (var content : createRecord.contents()) {
          var contentEntity = EmailRecordAttachmentEntity.builder()
              .productId(createRecord.productId())
              .applicationId(createRecord.applicationId())
              .recordEntryId(createRecord.entryId())
              .templateId(createRecord.templateId())
              .payloadId(createRecord.payloadId())
              .recordId(insertedEntity.getId())
              .filename(content.filename())
              .location(content.location())
              .size(content.size())
              .content(content.content())
              .build();
          attachmentEntities.add(contentEntity);
        }
      }
      var insertedAttachmentEntities = attachmentRepository.saveAll(attachmentEntities);

      return toDetailDto(insertedEntity, insertedAttachmentEntities);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Email record creation failed; createRecord: {}", createRecord, e);
      throw EmailException.of(
          "Failed to create email record; " + createRecord,
          ErrorType.EMAIL_RECORD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<EmailRecordDetailDto> createRecord(List<CreateRecordDto> createRecords) {
    try {
      var createRecordMap = createRecords.stream()
          .collect(Collectors.toMap(
              CreateRecordDto::getUniqueKey,
              Function.identity(),
              (c1, c2) -> c2));

      // NOTE  : 유니크키를 조회해서 키가 겹치는지 확인하는 부분은 파티셔닝 기능에서
      // 잠시 제거하는걸로 결정되었음
      var entities = createRecordMap.values().stream()
          .map(EmailRecordService::toEntity)
          .toList();
      var insertedEntities = recordRepository.saveAll(entities);
      return insertedEntities.stream().map(EmailRecordService::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Email records creation failure; createRecords: {}", createRecords, e);
      throw EmailException.of(
          "Failed to create email records; ",
          ErrorType.EMAIL_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<EmailRecordDetailDto> createPreEncryptedRecord(
      final List<EmailRecordPreEncryptedEntity> entities) {
    try {
      var entitiesMap = entities.stream()
          .collect(Collectors.toMap(
              EmailRecord::getUniqueKey,
              Function.identity(),
              (c1, c2) -> c2));

      var insertedEntities = preEncryptedRecordRepository.saveAll(entitiesMap.values());
      return insertedEntities.stream().map(EmailRecordService::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.error("Email records creation failure; createRecords: {}", entities, e);
      throw EmailException.of(
          "Failed to create email records; ",
          ErrorType.EMAIL_RECORDS_CREATING_ERROR,
          e);
    }
  }


  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsRequestSubmitted(
      final SafeSearchByRecordDto safeSearch,
      final String awsMsgId) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.entryId(),
          safeSearch.applicationId(), now.minusDays(RECORD_UPDATED_STATUS_DAY), now);

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}, awsMsgId: {}", safeSearch, awsMsgId);
        throw EmailException.of(
            "Email record not found; " + safeSearch + ", " + awsMsgId,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.REQUEST_SUBMITTED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to REQUEST_SUBMITTED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to REQUEST_SUBMITTED not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.REQUEST_SUBMITTED.name());
      entity.setAwsMessageId(awsMsgId);
      entity.setSubmittedAt(ZonedDateTime.now());

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record status updating to REQUEST_SUBMITTED failed; safeSearch: {}, awsMsgId: {}",
          safeSearch,
          awsMsgId,
          e);
      throw EmailException.of(
          "Failed to update email record status as REQUEST_SUBMITTED; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsRequestSubmitting(
      final SafeSearchByRecordDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.entryId(),
          safeSearch.applicationId(), now.minusDays(RECORD_UPDATED_STATUS_DAY), now);

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}", safeSearch);
        throw EmailException.of(
            "Email record not found; " + safeSearch,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.REQUEST_SUBMITTING.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to REQUEST_SUBMITTING; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to REQUEST_SUBMITTING not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.REQUEST_SUBMITTING.name());

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record status updating to REQUEST_SUBMITTING failed; safeSearch: {}",
          safeSearch,
          e);
      throw EmailException.of(
          "Failed to update email record status as REQUEST_SUBMITTING; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsRequestFailed(
      final SafeSearchByRecordDto safeSearch,
      final String reason) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.entryId(),
          safeSearch.applicationId(),
          now.minusDays(RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}, reason: {}", safeSearch, reason);
        throw EmailException.of(
            "Email record not found; " + safeSearch + ", " + reason,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.REQUEST_FAILED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to REQUEST_FAILED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to  not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.REQUEST_FAILED.name());
      entity.setFailedAt(ZonedDateTime.now());
      entity.setFailedReason(reason);

      var updatedRecordEntity = recordRepository.save(entity);

      return toDetailDto(updatedRecordEntity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record status updating to REQUEST_FAILED failed; safeSearch: {}, reason: {}",
          safeSearch,
          reason,
          e);
      throw EmailException.of(
          "Failed to update email record status as REQUEST_FAILED; " + safeSearch + ", " + reason,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordAsOpen(
      final SafeSearchByMessage safeSearch,
      final ZonedDateTime openedAt
  ) {
    try {
      var entity = getEmailRecordEntity(safeSearch.messageId(), safeSearch.recipientEmail());

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}", safeSearch);
        throw EmailException.of(
            "Email record not found; " + safeSearch,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.DELIVERED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to DELIVERED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to DELIVERED not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setEventType(AwsSesNotificationType.OPEN);
      entity.setOpenedAt(openedAt);

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Email record eventType updating to OPEN failed; safeSearch; {}", safeSearch);
      throw EmailException.of(
          "Failed to update email record status as OPEN; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsDelivered(
      final SafeSearchByMessage safeSearch,
      final ZonedDateTime deliveredAt,
      final String cspResultCode) {
    try {
      var entity = getEmailRecordEntity(safeSearch.messageId(), safeSearch.recipientEmail());

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}", safeSearch);
        throw EmailException.of(
            "Email record not found; " + safeSearch,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.DELIVERED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to DELIVERED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to DELIVERED not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.DELIVERED.name());
      entity.setDeliveredAt(deliveredAt);
      entity.setCspResultCode(cspResultCode);

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Email record status updating to DELIVERED failed; safeSearch; {}", safeSearch);
      throw EmailException.of(
          "Failed to update email record status as DELIVERED; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  private EmailRecordEntity getEmailRecordEntity(
      final String awsMessageId,
      final String recipientEmail) {
    var now = ZonedDateTime.now();
    var spec = SpecBuilder.builder(EmailRecordEntity.class)
        .ifNonNull(awsMessageId, EmailRecordSpecs::equalAwsMessageId)
//        .ifNonNull(recipientEmail, EmailRecordSpecs::equalRecipientEmail)
        .between(
            now.minusMonths(RECORD_UPDATED_STATUS_MONTH),
            now,
            EmailRecordSpecs::betweenFromToCreatedAt)
        .build();

    return recordRepository.findOne(spec);
  }

  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsDeliveryFailed(
      final SafeSearchByMessage safeSearch,
      final ZonedDateTime failedAt,
      final AwsSesBounceType bounceType,
      final AwsSesBounceSubType bounceSubType,
      final String cspResultCode,
      final String failedReason) {
    try {
      var entity = getEmailRecordEntity(safeSearch.messageId(), safeSearch.recipientEmail());

      if (Objects.isNull(entity)) {
        log.debug(
            "Email record not found; safeSearch: {}, bounceType: {}, bounceSubType: {}",
            safeSearch,
            bounceType,
            bounceSubType);
        throw EmailException.of(
            "Email record not found; " + safeSearch + ", " + bounceType + ", " + bounceSubType,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.DELIVERY_FAILED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to DELIVERY_FAILED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to DELIVERY_FAILED not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.DELIVERY_FAILED.name());
      entity.setFailedAt(failedAt);
      entity.setPrimaryDeliveryFailedType(bounceType.name());
      entity.setSecondaryDeliveryFailedType(bounceSubType.name());
      entity.setFailedReason(failedReason);
      entity.setCspResultCode(cspResultCode);

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record status updating to DELIVERY_FAILED failed; safeSearch; {}",
          safeSearch);
      throw EmailException.of(
          "Failed to update email record status as DELIVERY_FAILED; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordStatusAsDeliveryFailed(
      final SafeSearchByMessage safeSearch,
      final ZonedDateTime failedAt,
      final AwsSesComplaintFeedbackType feedbackType) {
    try {
      var entity = getEmailRecordEntity(safeSearch.messageId(), safeSearch.recipientEmail());

      if (Objects.isNull(entity)) {
        log.debug(
            "Email record not found; safeSearch: {}, feedbackType: {}",
            safeSearch,
            feedbackType);
        throw EmailException.of(
            "Email record not found; " + safeSearch + ", " + feedbackType,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      var status = EnumUtils.getEnumIgnoreCase(EmailRecordStatusType.class, entity.getStatus());

      if (!EmailRecordStatusType.DELIVERY_FAILED.previous().contains(status)) {
        log.error(
            "Email record not allowed to transit status from {} to DELIVERY_FAILED; safeSearch: {}",
            status,
            safeSearch);
        throw EmailException.of(
            "Email record status transition to DELIVERY_FAILED not allowed; " + status,
            ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
      }

      entity.setStatus(EmailRecordStatusType.DELIVERY_FAILED.name());
      entity.setFailedAt(failedAt);
      entity.setPrimaryDeliveryFailedType(feedbackType.name());

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record status updating to DELIVERY_FAILED failed; safeSearch; {}",
          safeSearch);
      throw EmailException.of(
          "Failed to update email record status as DELIVERY_FAILED; " + safeSearch,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailRecordDetailDto updateRecordSendResult(final UpdateRecordStatusDto updateRecordStatusDto) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndProductIdAndCreatedAtBetween(
          updateRecordStatusDto.recordId(),
          updateRecordStatusDto.entryId(),
          updateRecordStatusDto.productId(),
          now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY),
          now);

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; updateRecordStatusDto: {}", updateRecordStatusDto);
        throw EmailException.of(
            "Email record not found; " + updateRecordStatusDto,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      entity.setAwsMessageId(updateRecordStatusDto.awsMessageId());
      entity.setStatus(updateRecordStatusDto.status().name());
      entity.setSubmittedAt(updateRecordStatusDto.timestamp());

      if (updateRecordStatusDto.status() == EmailRecordStatusType.REQUEST_FAILED) {
        entity.setFailedAt(updateRecordStatusDto.timestamp());
        entity.setFailedReason(updateRecordStatusDto.failedReason());
      }

      var updatedRecord = recordRepository.save(entity);

      return toDetailDto(updatedRecord);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Failed to update email record status; updateRecordStatusDto; {}", updateRecordStatusDto);
      throw EmailException.of(
          "Failed to update email record status; " + updateRecordStatusDto,
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<EmailRecordEntryDetailDto> getRecordEntriesByProductId(
      final SafeSearchByProductDto safeSearch) {
    try {
      var specs = SpecBuilder.builder(EmailRecordEntryEntity.class)
          .ifNonNull(safeSearch.productId(), EmailRecordEntrySpecs::equalProductId)
          .between(safeSearch.from(), safeSearch.to(), EmailRecordEntrySpecs::betweenFromToCreatedAt)
          .ifNonNullBiDirection(safeSearch.searchKeyword(), Objects.toString(safeSearch.searchField(), null), EmailRecordEntrySpecs::equalSearchKeywordBySearchField)
          .ifNonNull(safeSearch.status(), EmailRecordEntrySpecs::equalStatus)
          .ifNonNull(safeSearch.sendType(), EmailRecordEntrySpecs::equalSendType)
          .build();

      var entries = entryRepository.findSliceAll(specs, safeSearch.pageRequest());

      return entries.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Email record entry page loading failed; safeSearch={}", safeSearch,
          e);
      throw EmailException.of(
          "Failed  to load email record entry page; " + safeSearch,
          ErrorType.EMAIL_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<EmailRecordEntryDetailDto> getRecordEntriesByApplicationId(
      final UUID applicationId,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final PageRequest pageRequest) {
    try {
      var entities = entryRepository.findByApplicationIdAndCreatedAtBetween(
          applicationId,
          from,
          to,
          pageRequest);

      return entities.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug(
          "Email record entry page loading failed; applicationId: {}, pageRequest: {}",
          applicationId,
          pageRequest,
          e);
      throw EmailException.of(
          "Failed  to load email record entry page; " + applicationId + ", " + pageRequest,
          ErrorType.EMAIL_RECORD_ENTRIES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailRecordEntryDetailDto getEntry(final SafeSearchByRecordEntryDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = entryRepository.findByIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.entryId(),
          safeSearch.applicationId(),
          now.minusMonths(RECORD_RETRY_MONTHS),
          now);

      if (entity == null) {
        throw EmailException.of(
            "Cannot find email record of given id; " + safeSearch.entryId(),
            ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email record entry loading failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to load email record entry; " + safeSearch,
          ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailRecordEntryDetailDto getEntry(final SafeSearchByProductRecordEntryDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = entryRepository.findByIdAndProductIdAndCreatedAtBetween(
          safeSearch.entryId(),
          safeSearch.productId(),
          now.minusMonths(RECORD_RETRY_MONTHS),
          now);

      if (entity == null) {
        throw EmailException.of(
            "Cannot find email record of given id; " + safeSearch.entryId(),
            ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email record entry loading failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to load email record entry; " + safeSearch,
          ErrorType.EMAIL_RECORD_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailRecordDetailDto> getRecords(final SafeSearchByRecordEntryDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entities = recordRepository.findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          safeSearch.entryId(),
          safeSearch.applicationId(),
          now.minusMonths(RECORD_RETRY_MONTHS),
          now);

      if (CollectionUtils.isEmpty(entities)) {
        log.debug("Email record list loading failed; safeSearch: {}", safeSearch);
        throw EmailException.of(
            "Cannot find send history related to entryId: {}" + safeSearch.entryId(),
            ErrorType.EMAIL_RECORDS_LOAD_ERROR);
      }

      return entities.stream().map(EmailRecordService::toDetailDto).toList();
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug("Email record list loading failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to load email record page; " + safeSearch,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Page<EmailRecordDetailDto> getRecords(
      final SafeSearchByRecordEntryDto safeSearch,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final PageRequest pageRequest) {
    try {
      var specBuilder = SpecBuilder.builder(EmailRecordEntity.class)
          .ifNonNull(safeSearch.entryId(), EmailRecordSpecs::equalEntryId)
          .ifNonNull(safeSearch.applicationId(), EmailRecordSpecs::equalApplicationId)
          .between(from, to, EmailRecordSpecs::betweenFromToCreatedAt);

      if (Objects.nonNull(safeSearch.bulkRecordNumber())) {
        final String collectorId = Long.toString(safeSearch.bulkRecordNumber()).substring(0, 13);
        final String recordSequence = Long.toString(safeSearch.bulkRecordNumber()).substring(13);

        specBuilder
            .ifNonNull(collectorId, EmailRecordSpecs::equalCollectorId)
            .ifNonNull(recordSequence, EmailRecordSpecs::equalRecordSequence);
      }

      var spec = specBuilder.build();

      var entities = recordRepository.findAll(spec, pageRequest);

      return entities.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record page loading failed; safeSearch: {}, pageRequest: {}",
          safeSearch,
          pageRequest,
          e);
      throw EmailException.of(
          "Failed to load email record page; " + safeSearch + ", " + pageRequest,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<EmailRecordDetailDto> getRecords(
      final UUID productId,
      final EmailRecordSearchOptions searchOption,
      final Set<String> sectors,
      final PageRequest pageRequest) {
    try {
      var spec = SpecBuilder.builder(EmailRecordEntity.class)
          .ifNonNull(productId, EmailRecordSpecs::equalProductId)
          .between(searchOption.from(), searchOption.to(), EmailRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), EmailRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.recipient(), EmailRecordSpecs::equalRecipientEmail)
          .ifNonNull(searchOption.sender(), EmailRecordSpecs::equalSenderEmail)
          .ifNonNull(searchOption.status(), EmailRecordSpecs::equalStatus)
          .ifNonNull(searchOption.templateId(), EmailRecordSpecs::equalTemplateId)
          .ifNonNull(searchOption.templateName(), EmailRecordSpecs::equalTemplateName)
          .ifNonNull(searchOption.eventType(), EmailRecordSpecs::equalEventType)
          .build();

      var entities = recordRepository.findAll(spec, sectors, pageRequest);

      return entities.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record page loading failed; productId: {}, searchOption: {} pageRequest: {}",
          productId,
          searchOption,
          pageRequest,
          e);
      throw EmailException.of(
          "Failed to load email record page; " + productId + ", " + pageRequest,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<EmailRecordDetailDto> getRecordsSlice(
      @NonNull final UUID applicationId,
      @NonNull final UUID recordEntryId,
      @NonNull final ZonedDateTime from,
      @NonNull final ZonedDateTime to,
      @NonNull final PageRequest pageRequest) {
    try {
      var entities = recordRepository.findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
          recordEntryId,
          applicationId,
          from,
          to,
          pageRequest
      );

      return entities.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record page loading failed; applicationId : {}, recordEntryId: {}, from={}, to={}, pageRequest: {}",
          applicationId,
          recordEntryId,
          from,
          to,
          pageRequest,
          e);
      throw EmailException.of(
          "Failed to load email record page; " + applicationId + ", " + pageRequest,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<EmailRecordDetailDto> getRecordsUsingZeroOffset(
      @NotNull final UUID entryId,
      final Integer recordId,
      @NotNull final EmailRecordStatusType status,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      final PageRequest pageRequest) {
    try {
      var entities = recordRepository.findAllByEntryIdAndStatusZeroOffset(entryId, recordId, status.name(), from, to, pageRequest);

      return entities.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.error("Email record load failure; recordEntryId: {}, recordId: {}", entryId, recordId, e);
      throw EmailException.of(
          String.format("Failed to load email recordEntryId=%s, recordId=%s", entryId, recordId),
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public int updateEmailRecordStatus(
      final Integer recordId,
      final EmailRecordStatusType beforeStatus,
      final EmailRecordStatusType afterStatus
  ) {
    try {
      return recordRepository.updateStatusByEntryId(recordId, beforeStatus.name(), afterStatus.name());
    } catch (PersistenceException e) {
      log.error("Updating Email record status failure; recordId: {}, beforeStatus: {}, afterStatus: {}", recordId, beforeStatus, afterStatus, e);
      throw EmailException.of(
          String.format("Failed to update email status. recordId=%s", recordId),
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Set<EmailRecordAttachmentDetailDto> getRecordAttachments(
      final UUID productId,
      final UUID applicationId,
      final UUID recordEntryId,
      final Integer recordId) {
    try {
      final var entities = attachmentRepository.findByProductIdAndApplicationIdAndRecordEntryIdAndRecordId(
          productId,
          applicationId,
          recordEntryId,
          recordId);

      return Streams.of(entities)
          .map(EmailRecordService::toDetailDto)
          .collect(Collectors.toSet());
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email attachment loading faileed; productId: {}, applicationID: {}, recordEntryId: {}, recoredId: {}",
          productId,
          applicationId,
          recordEntryId,
          recordId,
          e);
      throw EmailException.of(
          "Failed to load email record attachments; " + productId + ", " + applicationId + ", " +
              recordEntryId + ", " + recordId,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailRecordDetailDto getRecord(
      final SingleRecordSearchOptions searchOption,
      Set<String> sectors,
      UUID productId) {
    try {
      var spec = SpecBuilder.builder(EmailRecordEntity.class)
          .between(searchOption.from(), searchOption.to(), EmailRecordSpecs::betweenFromToCreatedAt)
          .ifNonNull(searchOption.recordId(), EmailRecordSpecs::equalEntryId)
          .ifNonNull(searchOption.recordNumber(), EmailRecordSpecs::equalId)
          .ifNonNull(productId, EmailRecordSpecs::equalProductId)
          .build();
      var entity = recordRepository.findOne(spec, sectors);

      return EmailRecordService.toDetailDto(entity);
    } catch (PersistenceException | EncryptedEntityException e) {
      log.debug(
          "Email record loading failed; searchOption: {}",
          searchOption,
          e);
      throw EmailException.of(
          "Failed to load email record; " + searchOption,
          ErrorType.EMAIL_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailRecordResult getRecord(SafeSearchByRecordDto safeSearch) {
    try {
      var now = ZonedDateTime.now();
      var entity = recordRepository.findByIdAndUniqueKey_EntryIdAndProductIdAndCreatedAtBetween(
          safeSearch.recordId(),
          safeSearch.entryId(),
          safeSearch.productId(), now.minusMonths(RECORD_RETRY_MONTHS), now);

      if (Objects.isNull(entity)) {
        log.debug("Email record not found; safeSearch: {}", safeSearch);
        throw EmailException.of(
            "Email record not found; " + safeSearch,
            ErrorType.EMAIL_RECORD_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug(
          "Email record loading failed; safeSearch; {}",
          safeSearch);
      throw EmailException.of(
          "Failed to load email record page; " + safeSearch,
          ErrorType.EMAIL_RECORD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<? extends EmailRecordEntryResult> getEntrySlice(
      final SafeSearchByApplicationDto safeSearch) {
    try {
      var specs = SpecBuilder.builder(EmailRecordEntryEntity.class)
          .ifNonNull(safeSearch.applicationId(), EmailRecordEntrySpecs::equalApplicationId)
          .between(safeSearch.from(), safeSearch.to(), EmailRecordEntrySpecs::betweenFromToCreatedAt)
          .ifNonNullBiDirection(safeSearch.searchKeyword(), Objects.toString(safeSearch.searchField(), null), EmailRecordEntrySpecs::equalSearchKeywordBySearchField)
          .ifNonNull(safeSearch.status(), EmailRecordEntrySpecs::equalStatus)
          .ifNonNull(safeSearch.sendType(), EmailRecordEntrySpecs::equalSendType)
          .build();

      var entries = entryRepository.findSliceAll(specs, safeSearch.pageRequest());

      return entries.map(EmailRecordService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug("Email record entries load failure; safeSearch: {}", safeSearch);
      throw EmailException.of(
          "Failed to load email record entries; " + safeSearch,
          ErrorType.EMAIL_RECORD_ENTRIES_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public List<EmailRecordStats> getRecordStats(UUID productId, UUID recordEntryId) {
    try {
      var now = ZonedDateTime.now();
      var list = recordRepository.findStatusCountByEntryId(productId, recordEntryId, now.minusDays(MAX_RECORD_UPDATED_STATUS_DAY), now);

      return list.stream().map(EmailRecordService::toDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Failed to load email stats; prooductId: {}, recordEntryId: {} ", productId, recordEntryId);
      throw EmailException.of(
          "Failed to load email stats records; " + recordEntryId,
          ErrorType.EMAIL_RECORDS_LOAD_ERROR,
          e
      );
    }
  }
}
