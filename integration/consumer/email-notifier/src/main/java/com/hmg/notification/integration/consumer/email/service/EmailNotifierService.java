package com.hmg.notification.integration.consumer.email.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecord;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSesQuotaExceededException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.HmgNotificationException;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordEntitySnapshotMetadata;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailScheduleTicket;
import com.hmg.notification.base.domain.email.record.EmailRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.CreateEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailSendResultDto;
import com.hmg.notification.base.domain.email.record.model.dto.GetEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.GetEmailRecordsDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByProductRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.email.schedule.model.dto.CreateEmailMessageScheduleDto;
import com.hmg.notification.base.domain.email.schedule.model.dto.EmailMessageScheduleDetailDto;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplatePayloadDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.integration.consumer.email.model.RecordEntryFetchDto;
import com.hmg.notification.integration.consumer.email.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.email.model.enumerate.RecordEntryFetchStatus;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.core.exception.SdkClientException;

@Slf4j
@Service
public class EmailNotifierService {

  private final AdminService adminService;
  protected final EmailService emailService;
  private final EmailRecordService recordService;
  private final EmailScheduleService emailScheduleService;
  protected final SendMetadataService sendMetadataService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;
  private final EmailTemplateService emailTemplateService;

  public EmailNotifierService(
      AdminService adminService,
      EmailService emailService,
      SendMetadataService sendMetadataService,
      EmailRecordService recordService,
      EmailScheduleService emailScheduleService,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager,
      EmailTemplateService emailTemplateService) {
    this.adminService = adminService;
    this.emailService = emailService;
    this.sendMetadataService = sendMetadataService;
    this.recordService = recordService;
    this.emailScheduleService = emailScheduleService;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
    this.emailTemplateService = emailTemplateService;
  }

  public static final EmailException BULK_SUBMIT_CLOSED_EXCEPTION =
      EmailException.of("Send request closed;", ErrorType.BULK_SUBMIT_CLOSED_ERROR);

  private static final EmailException EMAIL_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION =
      EmailException.of(
          "Cannot find default locale template payload;",
          ErrorType.EMAIL_TEMPLATE_DEFAULT_LOCALE_PAYLOAD_LOAD_ERROR);

  private CreateEmailRecordEntryDto toDetailDto(RecordEntryTicket ticket) {
    final var application = adminService.getEmailApplication(ticket.applicationId());
    final var recordEntryMetadata = EmailRecordEntryMetadata.of(ticket);
    final var templateWithPayloads = sendMetadataService.getTemplateSnapshot(recordEntryMetadata,
        EmailTemplateEntryPayloadsDetailDto.class);

    return CreateEmailRecordEntryDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.recordEntryId())
        .sendType(SendType.BULK)
        .senderEmail(application.fromEmail())
        .templateId(templateWithPayloads.entryId())
        .templateName(templateWithPayloads.name())
        .publishedAt(ticket.publishedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .scheduledAt(ticket.scheduledAt())
        .build();
  }

  public List<? extends EmailRecordEntryResult> createRecordEntries(
      List<? extends RecordEntryTicket> tickets) {
    try {
      final var insertedRecordEntries = tickets.stream()
          .map(this::toDetailDto)
          .toList();
      return emailService.createRecordEntry(insertedRecordEntries);
    } catch (Exception e) {
      log.error(
          "Inserting email record entries failed. count={}, e.message={}",
          tickets.size(),
          e.getMessage());
    }
    return null;
  }

  public List<EmailRecordDetailDto> createRecords(List<CreateRecordDto> createRecords) {
    try {
      return recordService.createRecord(createRecords);
    } catch (Exception e) {
      log.error(
          "Inserting email records failed. count={}, e.message={}",
          createRecords.size(),
          e.getMessage());
    }
    return null;
  }

  public EmailRecordDetailDto createRecord(CreateRecordDto createRecord) {
    try {
      return recordService.createRecord(createRecord);
    } catch (Exception e) {
      log.error(
          "Inserting email record failed. record={}, e.message={}",
          createRecord,
          e.getMessage());
    }
    return null;
  }

  public List<EmailRecordDetailDto> createPreEncryptedRecords(
      List<EmailRecordPreEncryptedEntity> entities) {
    try {
      return recordService.createPreEncryptedRecord(entities);
    } catch (Exception e) {
      log.error(
          "Inserting pre-encrypted email records failed. count={}, e.message={}",
          entities.size(),
          e.getMessage());
    }
    return null;
  }

  public List<EmailMessageScheduleDetailDto> createEmailMessageSchedules(
      final List<CreateEmailMessageScheduleDto> createEmailMessageScheduleDtoList) {
    return emailScheduleService.createEmailScheduledMessages(createEmailMessageScheduleDtoList);
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, CreateRecordDto>> send(
      List<SendTicketReferencePair<TICKET, CreateRecordDto>> createRecordPairs)
      throws PersistenceException, EncryptedEntityException {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
            createRecordPairs.parallelStream()
                .map(pair -> isAvailableToSend(pair.ticket(), pair.record().status()) ?
                    pair.withRecord(sendRecord(pair.record())) :
                    pair
                )
                .toList())
        .join();
  }

  public List<Pair<EmailScheduleTicket, UpdateRecordStatusDto>> sendScheduleTickets(
      List<EmailScheduleTicket> emailScheduleTickets) {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
            emailScheduleTickets.parallelStream()
                .map(scheduleTicket -> Pair.of(scheduleTicket, sendScheduleTicket(scheduleTicket)))
                .toList())
        .join();
  }

  public UpdateRecordStatusDto sendScheduleTicket(EmailScheduleTicket scheduleTicket) {
    try {
      if (isRetryCountExceeded(scheduleTicket.retryCount())) {
        return makeFailureUpdateRecordStatusDto(scheduleTicket, ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage());
      }

      if (!validateSubmittedAtAndMarkFailure(scheduleTicket.productId(), scheduleTicket.applicationId(), scheduleTicket.recordEntryId())) {
        return makeCanceledUpdateRecordStatusDto(scheduleTicket, BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }

      var emailRecord = getRecord(scheduleTicket.recordId(), scheduleTicket.createdAt());

      int updateCount = recordService.updateEmailRecordStatus(scheduleTicket.recordId(), EmailRecordStatusType.REQUEST_ACCEPTED, EmailRecordStatusType.REQUEST_SUBMITTING);

      if (updateCount == 0) {
        log.warn("[EmailNotifierService#sendScheduleTicket] Email record is not in ACCEPTED status. skip. recordId={}, status={}", scheduleTicket.recordId(), emailRecord.status());
        return null;
      }

      var payload = emailTemplateService.getPayload(SafeSearchByTemplatePayloadDto.builder()
          .payloadId(emailRecord.payloadId())
          .productId(emailRecord.productId())
          .build());

      var result = sendRecord(emailRecord, payload);

      return UpdateRecordStatusDto.builder()
          .entryId(emailRecord.entryId())
          .productId(emailRecord.productId())
          .recordId(emailRecord.recordId())
          .awsMessageId(result.awsMessageId())
          .timestamp(result.timestamp())
          .status(result.status())
          .failedReason(result.failedReason())
          .build();
    } catch (Exception e) {
      return makeFailureUpdateRecordStatusDto(scheduleTicket, e.getMessage());
    }
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

  private UpdateRecordStatusDto makeFailureUpdateRecordStatusDto(
      final EmailScheduleTicket scheduleTicket,
      final String failedReason) {
    return UpdateRecordStatusDto.builder()
        .entryId(scheduleTicket.recordEntryId())
        .productId(scheduleTicket.productId())
        .recordId(scheduleTicket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_FAILED)
        .failedReason(failedReason)
        .build();
  }

  private UpdateRecordStatusDto makeCanceledUpdateRecordStatusDto(
      final EmailScheduleTicket scheduleTicket,
      final String failedReason) {
    return UpdateRecordStatusDto.builder()
        .entryId(scheduleTicket.recordEntryId())
        .productId(scheduleTicket.productId())
        .recordId(scheduleTicket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_CANCELED)
        .failedReason(failedReason)
        .build();
  }

  /*
  Check if message is available to send
    1. REQUEST_ACCEPTED -> passes validation
    2. scheduledAt IS NULL -> message is not scheduled
*/
  private <TICKET extends RecordTicket> boolean isAvailableToSend(TICKET ticket,
      EmailRecordStatusType status) {
    var recordEntryMetadata = new EmailRecordEntryMetadata(ticket.productId(),
        ticket.applicationId(), ticket.recordEntryId(), null, null, null, null, null, null);
    var scheduledAt = sendMetadataService.getScheduledAt(recordEntryMetadata);

    return status == EmailRecordStatusType.REQUEST_ACCEPTED && scheduledAt == null;
  }

  public CreateRecordDto buildCreateRecord(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      Long collectorId,
      Long recordSequence,
      String toEmail,
      String toName,
      Map<String, String> parameters,
      ZonedDateTime requestedAt) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new EmailRecordEntryMetadata(
        productId,
        applicationId,
        recordEntryId,
        null,
        null,
        null,
        null,
        null,
        null);
    var failedReasonBuilder = new StringBuilder();
    var ableToResend = true;
    try {
      // record entry 메타데이터 획득 및 검증
      var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
      if (now.isAfter(submitClosedAt)) {
        failedReasonBuilder.append(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }
    } catch (SendMetadataException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading submitClosedAt. productId={} applicationId={} recordEntryId={}",
          productId,
          applicationId,
          recordEntryId,
          e);
      failedReasonBuilder.append("Unknown error with submitClosedAt; ");
    }

    EmailTemplateEntryPayloadsDetailDto template = null;
    EmailTemplatePayloadDetailDto templatePayload = null;
    String personalizedText = null;
    String personalizedHtml = null;
    String personalizedSubject = null;
    try {
      // 템플릿 변수 치환 및 검증
      template = sendMetadataService.getTemplateSnapshot(
          recordEntryMetadata,
          EmailTemplateEntryPayloadsDetailDto.class);
      templatePayload = template.payloads()
          .get(EmailTemplateService.DEFAULT_LOCALE);  // TODO fix after multi-locale template
      if (templatePayload == null) {
        throw EMAIL_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION;
      }

      personalizedText = EmailService.personalize(templatePayload.text(), parameters);
      personalizedHtml = EmailService.personalize(templatePayload.html(), parameters);
      personalizedSubject = EmailService.personalize(templatePayload.subject(), parameters);
    } catch (SendMetadataException | EmailException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading template snapshot. productId={} applicationId={} recordEntryId={}",
          productId,
          applicationId,
          recordEntryId,
          e);
      failedReasonBuilder.append("Unknown error with template; ");
    }

    EmailApplicationResult application = null;
    try {
      // TODO: All notifiers should be aware of resource sector.
      application = adminService.getEmailApplication(applicationId);
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading email application. productId={} applicationId={} recordEntryId={}",
          productId,
          applicationId,
          recordEntryId,
          e);
      failedReasonBuilder.append("Unknown error with application; ");
    }

    if (BooleanUtils.isTrue(application.isDomainOnly())) {
      ableToResend = false;
      failedReasonBuilder.append(
          ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_SEND_BULK_EMAIL_ERROR.getMessage());
    }

    var failedReason = failedReasonBuilder.toString();
    return CreateRecordDto.builder()
        .productId(application != null ? application.productId() : null)
        .applicationId(application != null ? application.applicationId() : null)
        .entryId(recordEntryId)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .fromEmail(application != null ? application.fromEmail() : null)
        .fromName(application != null ? application.fromName() : null)
        .toEmail(toEmail)
        .toName(toName)
        .templateId(templatePayload != null ? templatePayload.entryId() : null)
        .templateName(template != null ? template.name() : null)
        .payloadId(templatePayload != null ? templatePayload.payloadId() : null)
        .deliveryType(templatePayload != null ? templatePayload.deliveryType() : null)
        .subject(personalizedSubject)
        .text(personalizedText)
        .html(personalizedHtml)
        .contents(templatePayload != null ? templatePayload.contents() : Collections.emptyList())
        .attachments(
            templatePayload != null ? templatePayload.attachments() : Collections.emptyList())
        .status(StringUtils.hasText(failedReason) ?
            EmailRecordStatusType.REQUEST_FAILED :
            EmailRecordStatusType.REQUEST_ACCEPTED)
        .requestedAt(requestedAt)
        .failedReason(StringUtils.hasText(failedReason) ? failedReason : null)
        .failedAt(StringUtils.hasText(failedReason) ? now : null)
        .ableToResend(ableToResend)
        .build();
  }

  protected CreateRecordDto sendRecord(CreateRecordDto createRecord) {
    String awsMsgId = null;
    String failedReason = null;
    EmailRecordStatusType nextStatus;

    var application = adminService.getEmailApplication(createRecord.applicationId());

    try {
      awsMsgId = emailService.sendWithoutSave(
          application,
          createRecord.entryId(),
          Long.valueOf(
              String.format("%d%d", createRecord.collectorId(), createRecord.recordSequence())),
          createRecord.fromEmail(),
          createRecord.fromName(),
          createRecord.toEmail(),
          createRecord.toName(),
          createRecord.subject(),
          createRecord.text(),
          createRecord.html(),
          createRecord.deliveryType(),
          createRecord.contents(),
          createRecord.attachments()
      );
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTED;
    } catch (AwsSesQuotaExceededException e) {
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Waiting; ";
    } catch (AwsException e) {
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (SdkClientException e) {
      log.error("SdkClientException occurred - Sending Email. entryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(), createRecord.recordSequence(), e);
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Email. entryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(), createRecord.recordSequence(), e);
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = "Error; ";
    }
    var now = ZonedDateTime.now();
    return createRecord.toBuilder()
        .applicationId(createRecord.applicationId())
        .status(nextStatus)
        .awsMessageId(awsMsgId)
        .submittedAt(awsMsgId != null ? now : null)
        .failedReason(failedReason)
        .failedAt(failedReason != null ? now : null)
        .build();
  }

  protected EmailSendResultDto sendRecord(EmailRecord record,
      EmailTemplatePayloadDetailDto payload) {
    String awsMsgId = null;
    String failedReason = null;
    EmailRecordStatusType nextStatus;

    var application = adminService.getEmailApplication(record.applicationId());
    var ableToResend = true;

    try {
      awsMsgId = emailService.sendWithoutSave(
          application,
          record.entryId(),
          Long.valueOf(String.format("%d%d", record.collectorId(), record.recordSequence())),
          record.fromEmail(),
          record.fromName(),
          record.toEmail(),
          record.toName(),
          record.subject(),
          record.text(),
          record.html(),
          record.deliveryType(),
          payload.contents(),
          payload.attachments()
      );
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTED;
      ableToResend = false;
    } catch (AwsSesQuotaExceededException e) {
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Waiting; ";
    } catch (AwsException e) {
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (SdkClientException e) {
      log.error("SdkClientException occurred - Sending Email. entryId={} collectorId={} recordSequence={}", record.entryId(), record.collectorId(), record.recordSequence(), e);
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Email. entryId={} collectorId={} recordSequence={}", record.entryId(), record.collectorId(), record.recordSequence(), e);
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = "Error; ";
    }

    return EmailSendResultDto.of(record, nextStatus, failedReason, ableToResend, awsMsgId);
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, EmailRecordPreEncryptedEntity>> encryptRecords(
      List<SendTicketReferencePair<TICKET, CreateRecordDto>> pairs) {
    return pairs.stream()
        .map(pair -> SendTicketReferencePair.of(
            pair.ticket(),
            recordService.toEncryptedEntity(pair.record())))
        .toList();
  }

  public <TICKET extends RecordTicket> void putRecordSnapshotMetadata(
      List<SendTicketReferencePair<TICKET, EmailRecordPreEncryptedEntity>> pairs) {
    pairs.forEach(pair -> {
      var encryptedEntity = pair.record();
      sendMetadataService.putRecordSnapshotMetadata(
          new EmailRecordEntitySnapshotMetadata<>(
              encryptedEntity.getProductId(),
              encryptedEntity.getApplicationId(),
              encryptedEntity.getUniqueKey().getEntryId(),
              encryptedEntity.getUniqueKey().getCollectorId(),
              encryptedEntity.getUniqueKey().getRecordSequence(),
              encryptedEntity)
      );
    });
  }

  public <TICKET extends RecordTicket> void deleteMetadata(List<TICKET> recordTickets) {
    var recordMetadataList = recordTickets.stream()
        .map(emailRecordTicket -> new EmailRecordMetadata(
            emailRecordTicket.productId(),
            emailRecordTicket.applicationId(),
            emailRecordTicket.recordEntryId(),
            emailRecordTicket.collectorId(),
            emailRecordTicket.recordSequence(),
            null,
            null,
            null,
            null))
        .toList();
    sendMetadataService.deleteRecordMetadata(recordMetadataList);
  }

  public void deleteMetadataList(List<EmailRecordMetadata> emailRecordMetadataList) {
    sendMetadataService.deleteRecordMetadata(emailRecordMetadataList);
  }

  public EmailRecordDetailDto getRecord(
      final int recordNumber,
      final ZonedDateTime createdAt
  ) {
    var searchOption = SingleRecordSearchOptions.builder()
        .recordNumber(recordNumber)
        .from(createdAt.minusHours(1))
        .to(createdAt.plusHours(1))
        .build();

    return recordService.getRecord(searchOption, PredefinedSector.PRIVILEGED_SECTORS);
  }

  public Slice<? extends EmailRecordResult> getRecords(
      GetEmailRecordsDto dto
  ) {
    return emailService.getRecords(
        dto.applicationId(),
        dto.entryId(),
        dto.from(),
        dto.to(),
        dto.page(),
        dto.size(),
        "createdAt"
    );
  }

  public EmailRecordResult updateRecordStatus(final EmailRecordResendTicket ticket) {
    try {
      return emailService.updateRecordSendResult(
          ticket.recordId(),
          ticket.productId(),
          ticket.applicationId(),
          ticket.entryId(),
          ticket.status(),
          ticket.failedReason(),
          ticket.awsMessageId()
      );
    } catch (final HmgNotificationException e) {
      log.warn("Update record  status failed. recordId={}, applicationId={}", ticket.recordId(),
          ticket.applicationId(), e);
    }
    return null;
  }

  public EmailRecordResult updateRecordStatus(final UpdateRecordStatusDto updateRecordStatusDto) {
    try {
      return emailService.updateRecordSendResult(updateRecordStatusDto);
    } catch (final HmgNotificationException e) {
      log.error(
          "Update record status failed. updateRecordStatusDto={}",
          updateRecordStatusDto,
          e);
    }

    return null;
  }

  public RecordEntryFetchDto getRecordEntry(final GetEmailRecordEntryDto dto) {
    final var safeSearch = SafeSearchByProductRecordEntryDto.builder()
        .productId(dto.productId())
        .entryId(dto.entryId())
        .build();
    try {
      final var recordEntry = recordService.getEntry(safeSearch);
      if (recordEntry == null) {
        return RecordEntryFetchDto.of(safeSearch, RecordEntryFetchStatus.NOT_FOUND);
      }

      if (recordEntry.sendType() != dto.sendType()) {
        return RecordEntryFetchDto.of(recordEntry, RecordEntryFetchStatus.SEND_TYPE_MISMATCH);
      }

      if (recordEntry.submitClosedAt().isAfter(ZonedDateTime.now())) {
        return RecordEntryFetchDto.of(recordEntry, RecordEntryFetchStatus.SUBMIT_NOT_CLOSED);
      }

      return RecordEntryFetchDto.of(recordEntry, RecordEntryFetchStatus.SUCCESS);
    } catch (final HmgNotificationException e) {
      return RecordEntryFetchDto.of(safeSearch, RecordEntryFetchStatus.DB_ERROR);
    }
  }

  private boolean validateSubmittedAtAndMarkFailure(final UUID productId, final UUID applicationId,
      final UUID entryId) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new EmailRecordEntryMetadata(productId, applicationId, entryId, null,
        null, null, null, null, null);
    var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
    if (now.isAfter(submitClosedAt)) {
      return false;
    }

    return true;
  }

  public EmailRecordEntryResult createRecordEntry(CreateEmailRecordEntryDto createRecordEntry) {
    try {
      return emailService.createRecordEntry(createRecordEntry);
    } catch (Exception e) {
      log.error("Inserting email record entry failed. entry={}, e.message={}", createRecordEntry,
          e.getMessage());
    }
    return null;
  }

  public EmailSendResultDto resend(EmailRecord record) {
    final var payload = emailTemplateService.getPayload(SafeSearchByTemplatePayloadDto.builder()
        .payloadId(record.payloadId())
        .productId(record.productId()).build());

    return sendRecord(record, payload);
  }
}
