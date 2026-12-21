package com.hmg.notification.integration.consumer.sms.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.sms.NhnSmsClient;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.backends.sms.model.nhn.Recipient;
import com.hmg.notification.backends.sms.model.nhn.SendLmsRequest;
import com.hmg.notification.backends.sms.model.nhn.SendSmsRequest;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecord;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.HmgNotificationException;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntitySnapshotMetadata;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsScheduleTicket;
import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.sms.pipeline.model.communication.PipelineSmsSendRequestTicket;
import com.hmg.notification.base.domain.sms.record.SmsRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.GetSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.GetSmsRecordsDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsSendResultDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import com.hmg.notification.base.domain.sms.schedule.model.dto.CreateSmsMessageScheduleDto;
import com.hmg.notification.base.domain.sms.schedule.model.dto.SmsMessageScheduleDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedEntityException;
import com.hmg.notification.integration.consumer.sms.model.PhoneNumberBasedRecordIdentifierDto;
import com.hmg.notification.integration.consumer.sms.model.RecordEntryFetchDto;
import com.hmg.notification.integration.consumer.sms.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.sms.model.enumerate.RecordEntryFetchStatus;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.Slice;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class SmsNotifierService {

  private final AdminService adminService;
  private final SmsService smsService;
  private final SmsRecordService recordService;
  private final SmsScheduleService smsScheduleService;
  protected final SendMetadataService sendMetadataService;
  protected final NhnSmsClient nhnSmsClient;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;

  public SmsNotifierService(
      AdminService adminService,
      SmsService smsService,
      SendMetadataService sendMetadataService,
      SmsRecordService recordService,
      SmsScheduleService smsScheduleService,
      NhnSmsClient nhnSmsClient,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    this.adminService = adminService;
    this.smsService = smsService;
    this.sendMetadataService = sendMetadataService;
    this.recordService = recordService;
    this.smsScheduleService = smsScheduleService;
    this.nhnSmsClient = nhnSmsClient;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
  }

  private static final Pattern PHONE_NUMBER_PATTERN = Pattern.compile(
      "^(\\+?\\d{1,3})-(0?\\d{2,3})-(\\d{3,4})-(\\d{4})$|^(0\\d{1,2})-(\\d{3,4})-(\\d{4})$|^(\\+?\\d{1,3})(\\d{11})$|^(0\\d{1,2})(\\d{8})$");

  private static final SmsException SMS_INVALID_RECEIVER_NUMBER_FORMAT_EXCEPTION =
      SmsException.of("Invalid receiver number format;", ErrorType.SMS_INVALID_RECEIVER_NUMBER_FORMAT_ERROR);

  public static final SmsException BULK_SUBMIT_CLOSED_EXCEPTION =
      SmsException.of("Send request closed;", ErrorType.BULK_SUBMIT_CLOSED_ERROR);

  private static final SmsException SMS_CONTENT_BYTE_EXCEEDED_EXCEPTION =
      SmsException.of("SMS/LMS content byte limit exceeded;", ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR);

  private static final SmsException SMS_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION =
      SmsException.of("Cannot find default template payload;", ErrorType.SMS_TEMPLATE_DEFAULT_PAYLOAD_LOAD_ERROR);

  public List<? extends SmsRecordEntryResult> createRecordEntries(List<? extends RecordEntryTicket> tickets) {
    try {
      final var insertedRecordEntries = tickets.stream()
          .map(this::toDetailDto)
          .toList();
      return smsService.createRecordEntry(insertedRecordEntries);
    } catch (Exception e) {
      log.error("Inserting sms record entries failed. count={}, e.message={}", tickets.size(), e.getMessage());
    }
    return null;
  }

  private CreateSmsRecordEntryDto toDetailDto(RecordEntryTicket ticket) {
    var application = adminService.getSmsApplication(ticket.applicationId());
    var recordEntryMetadata = SmsRecordEntryMetadata.of(ticket);
    var templateWithPayloads = sendMetadataService.getTemplateSnapshot(recordEntryMetadata, SmsTemplateWithPayloadsDetailDto.class);

    final var payload = Streams.of(templateWithPayloads.payloads())
        .map(Map::values)
        .flatMap(Collection::stream)
        .findFirst()
        .orElseThrow(() -> SmsException.of(
            "Failed to get template payload with entry; Empty payload with given templateEntryId; "
                + ticket.templateId(),
            ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR));

    final var optOutNumber = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().number() : null;
    final var optOutType = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().type() : null;

    return CreateSmsRecordEntryDto.builder()
        .entryId(ticket.recordEntryId())
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .sendType(SendType.BULK)
        .senderNumber(application.senderNumber())
        .templateId(templateWithPayloads.entryId())
        .templateName(templateWithPayloads.name())
        .type(payload.type())
        .deliveryType(payload.deliveryType())
        .optOutNumber(optOutNumber)
        .optOutType(optOutType)
        .publishedAt(ticket.publishedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .scheduledAt(ticket.scheduledAt())
        .build();
  }


  public SmsRecordEntryResult createRecordEntry(CreateSmsRecordEntryDto createSmsRecordEntry) {
    try {
      return smsService.createRecordEntry(createSmsRecordEntry);
    } catch (Exception e) {
      log.error("Inserting sms record entries failed. entry={}, e.message={}", createSmsRecordEntry, e.getMessage());
    }
    return null;
  }

  public List<SmsRecordDetailDto> createRecords(List<CreateSmsRecordDto> createRecords) {
    try {
      return recordService.createRecord(createRecords);
    } catch (Exception e) {
      log.error("Inserting sms records failed. count={}, e.message={}", createRecords.size(), e.getMessage());
    }
    return null;
  }

  public SmsRecordDetailDto createRecord(CreateSmsRecordDto createSmsRecord) {
    try {
      return recordService.createRecord(createSmsRecord);
    } catch (Exception e) {
      log.error("Inserting sms record failed. e.message={}", e.getMessage());
    }
    return null;
  }

  public List<SmsRecordDetailDto> createPreEncryptedRecords(List<SmsRecordPreEncryptedEntity> entities) {
    try {
      return recordService.createPreEncryptedRecord(entities);
    } catch (Exception e) {
      log.error("Inserting pre-encrypted sms records failed. count={}, e.message={}", entities.size(), e.getMessage());
    }
    return null;
  }

  public List<SmsMessageScheduleDetailDto> createSmsMessageSchedules(final List<CreateSmsMessageScheduleDto> createSmsMessageScheduleDtoList) {
    return smsScheduleService.createSmsScheduledMessages(createSmsMessageScheduleDtoList);
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, CreateSmsRecordDto>> send(
      List<SendTicketReferencePair<TICKET, CreateSmsRecordDto>> createRecordPairs) throws PersistenceException, EncryptedEntityException {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
            createRecordPairs.parallelStream()
                .map(pair -> isAvailableToSend(pair.ticket(), pair.record().status()) ?
                    pair.withRecord(sendRecord(pair.record())) : pair
                )
                .toList())
        .join();
  }

  /*
    Check if message is available to send
      1. REQUEST_ACCEPTED -> passes validation
      2. scheduledAt IS NULL -> message is not scheduled
  */
  private <TICKET extends RecordTicket> boolean isAvailableToSend(TICKET ticket, SmsRecordStatusType status) {
    var recordEntryMetadata = new SmsRecordEntryMetadata(ticket.productId(), ticket.applicationId(), ticket.recordEntryId(), null, null, null, null, null, null, null);
    var scheduledAt = sendMetadataService.getScheduledAt(recordEntryMetadata);

    return status == SmsRecordStatusType.REQUEST_ACCEPTED && scheduledAt == null;
  }

  public SmsSendResultDto resend(final SmsRecord record) {
    return sendRecord(record);
  }

  public List<Pair<SmsScheduleTicket, UpdateRecordStatusDto>> sendScheduleTickets(List<SmsScheduleTicket> smsScheduleTickets) {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
            smsScheduleTickets.parallelStream()
                .map(scheduleTicket -> Pair.of(scheduleTicket, sendScheduleTicket(scheduleTicket)))
                .toList())
        .join();
  }

  public UpdateRecordStatusDto sendScheduleTicket(SmsScheduleTicket scheduleTicket) {
    try {
      if (isRetryCountExceeded(scheduleTicket.retryCount())) {
        return makeFailureUpdateRecordStatusDto(scheduleTicket, SmsRecordStatusType.REQUEST_FAILED, ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage());
      }

      if (!validateSubmittedAtAndMarkFailure(scheduleTicket.productId(), scheduleTicket.applicationId(), scheduleTicket.recordEntryId())) {
        return makeFailureUpdateRecordStatusDto(scheduleTicket, SmsRecordStatusType.REQUEST_CANCELED, BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }

      var smsRecord = getRecord(scheduleTicket.recordId(), scheduleTicket.createdAt());

      int updateCount = recordService.updateSmsRecordStatus(scheduleTicket.recordId(), SmsRecordStatusType.REQUEST_ACCEPTED, SmsRecordStatusType.REQUEST_SUBMITTING);

      if (updateCount == 0) {
        log.warn("[SmsNotifierService#sendScheduleTicket] Sms record is not in ACCEPTED status. skip. recordId={}, status={}", scheduleTicket.recordId(), smsRecord.status());
        return null;
      }

      var result = sendRecord(smsRecord);

      return UpdateRecordStatusDto.builder()
          .entryId(smsRecord.entryId())
          .recordId(smsRecord.recordId())
          .identifier(result.identifier())
          .timestamp(result.timestamp())
          .status(result.status())
          .failedReason(result.failedReason())
          .ableToResend(result.ableToResend())
          .build();
    } catch (Exception e) {
      return makeFailureUpdateRecordStatusDto(scheduleTicket, SmsRecordStatusType.REQUEST_FAILED, e.getMessage());
    }
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

  private UpdateRecordStatusDto makeFailureUpdateRecordStatusDto(final SmsScheduleTicket scheduleTicket, final SmsRecordStatusType status, final String failedReason) {
    return UpdateRecordStatusDto.builder()
        .entryId(scheduleTicket.recordEntryId())
        .recordId(scheduleTicket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(status)
        .failedReason(failedReason)
        .ableToResend(true)
        .build();
  }

  public SmsRecordResult send(PipelineSmsSendRequestTicket ticket) {
    var application = adminService.getSmsApplication(ticket.applicationId());

    var templateWithPayloads = smsService.getTemplate(ticket.productId(), ticket.sectors(), ticket.templateId());

    if (!PredefinedSector.isApproved(templateWithPayloads.sectors(), ticket.sectors())) {
      throw SmsException.of(
          "Failed to load sms template; " + ticket.templateId(),
          ErrorType.SMS_TEMPLATES_LOAD_ERROR
      );
    }

    final var payload = Streams.of(templateWithPayloads.payloads())
        .map(Map::values)
        .flatMap(Collection::stream)
        .findFirst()
        .orElseThrow(() -> SmsException.of(
            "Failed to get template payload with entry; Empty payload with given templateEntryId; "
                + ticket.templateId(),
            ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR));

    final var optOutNumber = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().number() : null;
    final var optOutType = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().type() : null;

    var recordEntry = smsService.createRecordEntry(
        ticket.productId(),
        ticket.applicationId(),
        SendType.PIPELINE,
        MessageSizeLimitPolicy.FAILED,
        application.senderNumber(),
        ticket.templateId(),
        templateWithPayloads.name(),
        payload.type(),
        payload.deliveryType(),
        optOutNumber,
        optOutType
    );

    return smsService.send(
        application,
        application.applicationRegion(),
        payload,
        recordEntry,
        ticket.receiverNumber(),
        ticket.senderNumber(),
        ticket.parameters(),
        MessageSizeLimitPolicy.FAILED,
        ticket.billingKey(),
        null
    );
  }

  public CreateSmsRecordDto buildCreateRecord(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      String billingKey,
      Long collectorId,
      Long recordSequence,
      String receiverNumber,
      Map<String, String> parameters,
      ZonedDateTime requestedAt) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new SmsRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null, null);
    Pair<SmsRecordStatusType, String> statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_ACCEPTED, null);
    var ableToResend = true;
    // 수신자 정보 검증
    if (!PHONE_NUMBER_PATTERN.matcher(receiverNumber).matches()) {
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, SMS_INVALID_RECEIVER_NUMBER_FORMAT_EXCEPTION.getMessage());
      ableToResend = false;
    }
    try {
      // record entry 메타데이터 획득 및 검증
      var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
      if (now.isAfter(submitClosedAt)) {
        statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_CANCELED, BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }
    } catch (SendMetadataException | SmsException e) {
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, e.getMessage());
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading submitClosedAt. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, "Unknown error with submitClosedAt; ");
    }

    if (StringUtils.hasText(billingKey)) {
      try {
        adminService.validateBillingKey(productId, billingKey);
      } catch (Exception e) {
        log.warn("Unknown exception occurred - Validating billing key. productId={} billingKey={}", productId, billingKey, e);
        statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, "Unknown error with billing key; ");
      }
    }

    SmsTemplateWithPayloadsDetailDto template = null;
    SmsTemplatePayloadDetailDto templatePayload = null;
    String personalizedTitle = null;
    String personalizedBody = null;
    String optOutNumber = null;
    SmsOptOutType optOutType = null;
    Pair<Integer, String> e164PhoneNumber = Pair.of(null, null);
    try {
      // 템플릿 변수 치환 및 검증
      template = sendMetadataService.getTemplateSnapshot(
          recordEntryMetadata,
          SmsTemplateWithPayloadsDetailDto.class);
      templatePayload = template.payloads().values().stream()
          .findFirst()
          .orElseThrow(() -> SMS_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION);
      final var personalizedTitleBodyPair = SmsService.personalize(
          templatePayload.type(),
          templatePayload.deliveryType(),
          templatePayload.title(),
          templatePayload.body(),
          parameters,
          templatePayload.optOutSetting());
      personalizedTitle = personalizedTitleBodyPair.getLeft();
      personalizedBody = personalizedTitleBodyPair.getRight();
      optOutNumber = templatePayload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? templatePayload.optOutSetting().number() : null;
      optOutType = templatePayload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? templatePayload.optOutSetting().type() : null;
      e164PhoneNumber = PhoneUtils.formatToE164(receiverNumber);
      if (smsService.contentByteExceeded(templatePayload.type(), personalizedTitle, personalizedBody)) {
        statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, SMS_CONTENT_BYTE_EXCEEDED_EXCEPTION.getMessage());
        ableToResend = false;
      }
    } catch (SendMetadataException | SmsException e) {
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, e.getMessage());
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading template snapshot. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, "Unknown error with template; ");
    }

    SmsApplicationResult application = null;
    try {
      // TODO: All notifiers should be aware of resource sector.
      application = adminService.getSmsApplication(applicationId);
    } catch (Exception e) {
      log.error("Unknown exception occurred - Loading sms application. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      statusAndFailedReasonPair = Pair.of(SmsRecordStatusType.REQUEST_FAILED, "Unknown error with application; ");
    }

    return CreateSmsRecordDto.builder()
        .productId(application != null ? application.productId() : null)
        .applicationId(application != null ? application.applicationId() : null)
        .entryId(recordEntryId)
        .collectorId(collectorId)
        .billingKey(billingKey)
        .recordSequence(recordSequence)
        .senderNumber(application != null ? application.senderNumber() : null)
        .countryCode(e164PhoneNumber.getLeft())
        .recipientNumber(receiverNumber)
        .optOutNumber(optOutNumber)
        .optOutType(optOutType)
        .templateId(templatePayload != null ? templatePayload.entryId() : null)
        .templateName(template != null ? template.name() : null)
        .payloadId(templatePayload != null ? templatePayload.payloadId() : null)
        .type(templatePayload != null ? templatePayload.type() : null)
        .title(personalizedTitle)
        .body(personalizedBody)
        .status(statusAndFailedReasonPair.getLeft())
        .requestedAt(requestedAt)
        .requestTarget(SmsTargetType.NHN)
        .failedReason(statusAndFailedReasonPair.getRight())
        .failedAt(statusAndFailedReasonPair.getLeft() == SmsRecordStatusType.REQUEST_FAILED ? now : null)
        .ableToResend(ableToResend)
        .build();
  }


  protected SmsSendResultDto sendRecord(final SmsRecord record) {
    final var now = ZonedDateTime.now();
    final var productId = record.productId();
    final var applicationId = record.applicationId();
    final var recordEntryId = record.entryId();
    final var recordEntryMetadata = new SmsRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null, null);
    PhoneNumberBasedRecordIdentifier recordIdentifier = null;
    String failedReason = null;
    SmsRecordStatusType nextStatus;
    var ableToResend = true;
    final var billingKey = adminService.createCspBillingKey(
        record.productId(),
        record.billingKey());
    final var isAdvertisement = record.deliveryType() == SmsDeliveryType.ADVERTISEMENT && record.optOutType() == SmsOptOutType.NHN;

    try {
      recordIdentifier = switch (record.type()) {
        case SMS -> {
          log.debug(
              "Sending SMS. recordEntryId={} collectorId={} recordSequence={}",
              record.entryId(),
              record.collectorId(),
              record.recordSequence());
          var sendResponse = nhnSmsClient.sendSms(
              SendSmsRequest.builder()
                  .sendNo(record.senderNumber())
                  .recipientList(List.of(Recipient.of(record.recipientNumber())))
                  .senderGroupingKey(billingKey)
                  .body(record.body())
                  .build(),
              isAdvertisement);
          sendResponse.verifySingleSendResult();
          yield PhoneNumberBasedRecordIdentifierDto.builder()
              .requestId(sendResponse.data().requestId())
              .recipientSeq(sendResponse.data()
                  .sendResultList()
                  .get(0)
                  .recipientSeq())
              .build();
        }
        case LMS -> {
          log.debug(
              "Sending LMS. recordEntryId={} collectorId={} recordSequence={}",
              record.entryId(),
              record.collectorId(),
              record.recordSequence());
          var sendResponse = nhnSmsClient.sendLms(
              SendLmsRequest.builder()
                  .sendNo(record.senderNumber())
                  .recipientList(List.of(Recipient.of(record.recipientNumber())))
                  .senderGroupingKey(billingKey)
                  .title(record.title())
                  .body(record.body())
                  .build(),
              isAdvertisement);
          sendResponse.verifySingleSendResult();
          yield PhoneNumberBasedRecordIdentifierDto.builder()
              .requestId(sendResponse.data().requestId())
              .recipientSeq(sendResponse.data()
                  .sendResultList()
                  .get(0)
                  .recipientSeq())
              .build();
        }
        default -> throw new IllegalStateException("Unsupported sms type for " + record.type());
      };
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTED;
      ableToResend = false;
    } catch (NhnCloudException e) {
      nextStatus = SmsRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (RestClientException e) {
      log.error("RestClientException occurred - Sending SMS. entryId={} collectorId={} recordSequence={}", record.entryId(), record.collectorId(), record.recordSequence(), e);
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending SMS. entryId={} collectorId={} recordSequence={}", record.entryId(), record.collectorId(), record.recordSequence(), e);
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "Error; ";
    }
    return SmsSendResultDto.of(record, nextStatus, failedReason, ableToResend, recordIdentifier);
  }

  protected CreateSmsRecordDto sendRecord(CreateSmsRecordDto createRecord) {
    PhoneNumberBasedRecordIdentifier recordIdentifier = null;
    String failedReason = null;
    SmsRecordStatusType nextStatus;
    var billingKey = adminService.createCspBillingKey(createRecord.productId(), createRecord.billingKey());
    final var isAdvertisement = createRecord.deliveryType() == SmsDeliveryType.ADVERTISEMENT && createRecord.optOutType() == SmsOptOutType.NHN;
    try {
      recordIdentifier = switch (createRecord.type()) {
        case SMS -> {
          log.debug("Sending SMS. recordEntryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(),
              createRecord.recordSequence());
          var sendResponse = nhnSmsClient.sendSms(
              SendSmsRequest.builder()
                  .sendNo(createRecord.senderNumber())
                  .recipientList(List.of(Recipient.of(createRecord.recipientNumber())))
                  .senderGroupingKey(billingKey)
                  .body(createRecord.body())
                  .build(),
              createRecord.deliveryType() == SmsDeliveryType.ADVERTISEMENT);
          sendResponse.verifySingleSendResult();
          yield PhoneNumberBasedRecordIdentifierDto.builder()
              .requestId(sendResponse.data().requestId())
              .recipientSeq(sendResponse.data()
                  .sendResultList()
                  .get(0)
                  .recipientSeq())
              .build();
        }
        case LMS -> {
          log.debug("Sending LMS. recordEntryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(),
              createRecord.recordSequence());
          var sendResponse = nhnSmsClient.sendLms(
              SendLmsRequest.builder()
                  .sendNo(createRecord.senderNumber())
                  .recipientList(List.of(Recipient.of(createRecord.recipientNumber())))
                  .senderGroupingKey(billingKey)
                  .title(createRecord.title())
                  .body(createRecord.body())
                  .build(),
              createRecord.deliveryType() == SmsDeliveryType.ADVERTISEMENT);
          sendResponse.verifySingleSendResult();
          yield PhoneNumberBasedRecordIdentifierDto.builder()
              .requestId(sendResponse.data().requestId())
              .recipientSeq(sendResponse.data()
                  .sendResultList()
                  .get(0)
                  .recipientSeq())
              .build();
        }
        default -> throw new IllegalStateException("Unsupported sms type for " + createRecord.type());
      };
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTED;
    } catch (NhnCloudException e) {
      nextStatus = SmsRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (RestClientException e) {
      log.error("RestClientException occurred - Sending SMS. entryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(), createRecord.recordSequence(), e);
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending SMS. entryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(), createRecord.recordSequence(), e);
      nextStatus = SmsRecordStatusType.REQUEST_FAILED;
      failedReason = "Error; ";
    }
    var now = ZonedDateTime.now();
    return createRecord.toBuilder()
        .applicationId(createRecord.applicationId())
        .requestId(Optional.ofNullable(recordIdentifier).map(PhoneNumberBasedRecordIdentifier::requestId).orElse(null))
        .recipientSeq(Optional.ofNullable(recordIdentifier).map(PhoneNumberBasedRecordIdentifier::recipientSeq).orElse(null))
        .submittedAt(recordIdentifier != null ? now : null)
        .status(nextStatus)
        .failedReason(failedReason)
        .failedAt(failedReason != null ? now : null)
        .build();
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, SmsRecordPreEncryptedEntity>> encryptRecords(
      List<SendTicketReferencePair<TICKET, CreateSmsRecordDto>> pairs) {
    return pairs.stream()
        .map(pair -> SendTicketReferencePair.of(pair.ticket(), recordService.toEncryptedEntity(pair.record())))
        .toList();
  }

  public <TICKET extends RecordTicket> void putRecordSnapshotMetadata(
      List<SendTicketReferencePair<TICKET, SmsRecordPreEncryptedEntity>> pairs) {
    pairs.forEach(pair -> {
      var encryptedEntity = pair.record();
      sendMetadataService.putRecordSnapshotMetadata(
          new SmsRecordEntitySnapshotMetadata<>(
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
        .map(smsRecordTicket -> new SmsRecordMetadata(
            smsRecordTicket.productId(),
            smsRecordTicket.applicationId(),
            smsRecordTicket.recordEntryId(),
            smsRecordTicket.collectorId(),
            smsRecordTicket.recordSequence(),
            null,
            null,
            null))
        .toList();
    sendMetadataService.deleteRecordMetadata(recordMetadataList);
  }

  public void deleteMetadataList(List<SmsRecordMetadata> smsRecordMetadataList) {
    sendMetadataService.deleteRecordMetadata(smsRecordMetadataList);
  }

  public RecordEntryFetchDto getRecordEntry(final GetSmsRecordEntryDto dto) {
    final var safeSearch = SafeSearchBySingleRecordEntryDto.builder()
        .productId(dto.productId())
        .recordEntryId(dto.entryId())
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

  public Slice<? extends SmsRecordResult> getRecords(final GetSmsRecordsDto dto) {
    return smsService.getRecords(
        dto.applicationId(),
        dto.entryId(),
        dto.from(),
        dto.to(),
        dto.page(),
        20,
        "createdAt");
  }

  public SmsRecordResult updateRecordStatus(final SmsRecordResendTicket ticket) {
    try {
      final var identifier = PhoneNumberBasedRecordIdentifierDto.builder()
          .requestId(ticket.requestId())
          .recipientSeq(ticket.recipientSeq())
          .build();
      log.warn("Updating record status for {}", ticket);
      return smsService.updateRecordSendResult(
          ticket.recordId(),
          ticket.applicationId(),
          ticket.status(),
          identifier,
          ticket.failedReason());
    } catch (final HmgNotificationException e) {
      log.warn(
          "Update record status failed. recordId={} applicationId={}",
          ticket.recordId(),
          ticket.applicationId(),
          e);
    }

    return null;
  }

  public SmsRecordResult updateRecordStatus(final UpdateRecordStatusDto updateRecordStatusDto) {
    try {
      return smsService.updateRecordSendResult(updateRecordStatusDto);
    } catch (final HmgNotificationException e) {
      log.error(
          "Update record status failed. updateRecordStatusDto={}",
          updateRecordStatusDto,
          e);
    }

    return null;
  }

  public SmsRecordDetailDto getRecord(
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

  private boolean validateSubmittedAtAndMarkFailure(final UUID productId, final UUID applicationId, final UUID entryId) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new SmsRecordEntryMetadata(productId, applicationId, entryId, null, null, null, null, null, null, null);
    var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
    if (now.isAfter(submitClosedAt)) {
      return false;
    }

    return true;
  }
}
