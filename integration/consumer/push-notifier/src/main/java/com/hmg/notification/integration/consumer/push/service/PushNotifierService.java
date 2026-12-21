package com.hmg.notification.integration.consumer.push.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.push.PushService;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceResult;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecord;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSnsQuotaExceededException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.HmgNotificationException;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordEntitySnapshotMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushScheduleTicket;
import com.hmg.notification.base.common.utils.SafeNullUtils;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.push.device.PushDeviceService;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdDto;
import com.hmg.notification.base.domain.push.record.PushRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.GetPushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.GetPushRecordsDto;
import com.hmg.notification.base.domain.push.record.model.dto.InsertRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushSendResultDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.push.schedule.PushScheduleService;
import com.hmg.notification.base.domain.push.schedule.model.dto.CreatePushMessageScheduleDto;
import com.hmg.notification.base.domain.push.schedule.model.dto.PushMessageScheduleDetailDto;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplatePayloadDetailDto;
import com.hmg.notification.integration.consumer.push.model.RecordEntryFetchDto;
import com.hmg.notification.integration.consumer.push.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.push.model.enumerate.RecordEntryFetchStatus;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class PushNotifierService {

  private static final PushException BULK_SUBMIT_CLOSED_EXCEPTION =
      PushException.of("Send request closed;", ErrorType.BULK_SUBMIT_CLOSED_ERROR);
  private static final PushException PUSH_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION =
      PushException.of("Cannot find default locale template payload;",
          ErrorType.PUSH_TEMPLATE_DEFAULT_LOCALE_PAYLOAD_LOAD_ERROR);
  private static final PushException PUSH_DEVICE_NOT_FOUND_EXCEPTION =
      PushException.of("Cannot find any device;", ErrorType.PUSH_DEVICE_NOT_FOUND_ERROR);

  private final PushService pushService;
  private final SendMetadataService sendMetadataService;
  private final PushDeviceService pushDeviceService;
  private final AdminService adminService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;
  private final PushRecordService pushRecordService;
  private final PushScheduleService pushScheduleService;
  private final PushTemplateService pushTemplateService;

  public PushNotifierService(
      PushService pushService,
      SendMetadataService sendMetadataService,
      PushDeviceService pushDeviceService,
      AdminService adminService,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager,
      PushRecordService pushRecordService,
      PushScheduleService pushScheduleService, PushTemplateService pushTemplateService) {
    this.pushService = pushService;
    this.sendMetadataService = sendMetadataService;
    this.pushDeviceService = pushDeviceService;
    this.adminService = adminService;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
    this.pushRecordService = pushRecordService;
    this.pushScheduleService = pushScheduleService;
    this.pushTemplateService = pushTemplateService;
  }


  public List<? extends PushRecordEntryResult> createRecordEntries(
      List<? extends RecordEntryTicket> tickets) {
    try {
      final var insertedRecordEntries = tickets.stream()
          .map(this::toDetailDto)
          .toList();

      return pushRecordService.createRecordEntries(insertedRecordEntries);
    } catch (Exception e) {
      log.error("Inserting push record entries failed. count={}, e.message={}",
          tickets.size(), e.getMessage());
    }
    return null;
  }

  public PushRecordEntryResult createRecordEntry(CreatePushRecordEntryDto createPushRecordEntry) {
    try {
      return pushRecordService.createRecordEntry(createPushRecordEntry);
    } catch (Exception e) {
      log.error("Inserting push record entry failed. entry={}. e.message={}", createPushRecordEntry, e.getMessage());
    }

    return null;
  }

  private CreatePushRecordEntryDto toDetailDto(RecordEntryTicket ticket) {
    var recordEntryMetadata = PushRecordEntryMetadata.of(ticket);
    var templateDetailDto = sendMetadataService.getTemplateSnapshot(recordEntryMetadata, PushTemplateDetailDto.class);

    return CreatePushRecordEntryDto.builder()
        .entryId(ticket.recordEntryId())
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .sendType(SendType.BULK)
        .templateId(ticket.templateId())
        .templateName(templateDetailDto.name())
        .requestClosedAt(ticket.requestClosedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .scheduledAt(ticket.scheduledAt())
        .build();
  }

  public List<InsertRecordDto> buildCreateRecord(
      UUID productId, UUID applicationId, UUID recordEntryId, Long collectorId, Long recordSequence,
      String deviceId, String alias, Map<String, String> parameters, ZonedDateTime requestedAt) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new PushRecordEntryMetadata(productId,
        applicationId, recordEntryId, null, null, null, null, null, null);
    var failedReasonBuilder = new StringBuilder();
    var ableToResend = true;

    try {
      validationSubmitClosedAt(recordEntryMetadata, now, failedReasonBuilder);
    } catch (SendMetadataException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading submitClosedAt. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      failedReasonBuilder.append("Unknown error with submitClosedAt; ");
    }

    List<? extends PushDeviceResult> devices = devices = getDevices(applicationId, deviceId, alias);

    if (CollectionUtils.isEmpty(devices)) {
      log.info(
          "deviceId is not founded; productId={} applicationId={} recordEntryId={} alias={} deviceId={}",
          productId, applicationId, recordEntryId, alias, deviceId);
      ableToResend = false;
      failedReasonBuilder.append(PUSH_DEVICE_NOT_FOUND_EXCEPTION.getMessage());
      return List.of(InsertRecordDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .collectorId(collectorId)
          .deviceId(SafeNullUtils.safeFromUuid(deviceId))
          .alias(alias)
          .recordSequence(recordSequence)
          .methodKey(StringUtils.hasText(deviceId) ? PushMessageMode.DEVICE_BY_TEMPLATE.name()
              : PushMessageMode.ALIAS_BY_TEMPLATE.name())
          .status(PushRecordStatusType.REQUEST_FAILED)
          .failedReason(failedReasonBuilder.toString())
          .failedAt(now)
          .requestedAt(requestedAt)
          .ableToResend(ableToResend)
          .build());
    }

    // 템플릿 변수 치환 및 검증
    PushTemplateDetailDto template = null;
    try {
      template = getTemplateMetaData(recordEntryMetadata);
    } catch (SendMetadataException | EmailException e) {
      failedReasonBuilder.append(e.getMessage());
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading template snapshot. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      failedReasonBuilder.append("Unknown error with template; ");
    }

    // send 전 dto 형태로 변환 및 personalize
    String failedReason = failedReasonBuilder.toString();
    List<InsertRecordDto> results = new ArrayList<>();
    for (var device : devices) {
      var record = createInsertRecord(
          productId,
          applicationId,
          recordEntryId,
          collectorId,
          recordSequence,
          deviceId,
          alias,
          parameters,
          requestedAt,
          device,
          failedReason,
          template,
          now,
          ableToResend);
      results.add(record);
    }
    return results;
  }

  private InsertRecordDto createInsertRecord(
      final UUID productId,
      final UUID applicationId,
      final UUID recordEntryId,
      final Long collectorId,
      final Long recordSequence,
      final String deviceId,
      final String alias,
      final Map<String, String> parameters,
      final ZonedDateTime requestedAt,
      final PushDeviceResult device,
      final String failedReason,
      final PushTemplateDetailDto template,
      final ZonedDateTime now,
      Boolean ableToResend) {
    var personalFailedReason = new StringBuilder(failedReason);
    String personalizeApns = null;
    String personalizeGcm = null;
    String personalizeDefault = null;
    PushApplicationResult application = null;
    PushTemplatePayloadDetailDto payload = null;
    String personalizeAwsPayload = null;
    try {
      payload =
          template.localizedPayloads().get(device.locale()) == null ? template.localizedPayloads()
              .get(template.defaultLocale())
              : template.localizedPayloads().get(device.locale());
      personalizeApns = PushService.personalize(payload.apnsPayload(), parameters);
      personalizeGcm = PushService.personalize(payload.gcmPayload(), parameters);
      personalizeDefault = PushService.personalize(payload.defaultPayload(), parameters);

      personalizeAwsPayload = pushService.buildAwsPayload(
          personalizeApns,
          personalizeGcm,
          personalizeDefault);

      // application 정보 확인
      application = adminService.getPushApplication(applicationId);
    } catch (Exception e) {
      log.error(
          "Unknown exception occurred - Loading template snapshot. productId={} applicationId={} recordEntryId={}",
          productId, applicationId, recordEntryId, e);
      personalFailedReason.append("Unknown error with template; ");
      ableToResend = false;
    }

    return InsertRecordDto.builder()
        .productId(productId)
        .applicationId(application != null ? application.applicationId() : null)
        .entryId(recordEntryId)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .payloadId(payload != null ? payload.payloadId() : null)
        .templateId(template.entryId())
        .templateName(template.name())
        .methodKey(StringUtils.hasText(deviceId) ? PushMessageMode.DEVICE_BY_TEMPLATE.name()
            : PushMessageMode.ALIAS_BY_TEMPLATE.name())
        .awsPayload(personalizeAwsPayload)
        .alias(alias)
        .deviceId(device.deviceId())
        .token(device.token())
        .deviceUuid(device.deviceUuid())
        .awsEndpointArn(device.awsEndpointArn())
        .platform(device.platform())
        .locale(device.locale())
        .model(device.model())
        .os(device.os())
        .os(device.osVersion())
        .appVersion(device.appVersion())
        .tags(template.tags())
        .status(StringUtils.hasText(personalFailedReason.toString())
            ? PushRecordStatusType.REQUEST_FAILED : PushRecordStatusType.REQUEST_ACCEPTED)
        .requestedAt(requestedAt)
        .failedReason(personalFailedReason.toString())
        .failedAt(now)
        .ableToResend(ableToResend)
        .build();
  }

  private PushTemplateDetailDto getTemplateMetaData(PushRecordEntryMetadata recordEntryMetadata) {
    var template = sendMetadataService.getTemplateSnapshot(
        recordEntryMetadata,
        PushTemplateDetailDto.class
    );
    if (template == null) {
      throw PUSH_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION;
    }
    var templatePayloads = template.localizedPayloads();

    if (templatePayloads == null || templatePayloads.get(template.defaultLocale()) == null) {
      throw PUSH_TEMPLATE_DEFAULT_PAYLOAD_NOT_FOUND_EXCEPTION;
    }

    return template;
  }

  private List<? extends PushDeviceResult> getDevices(UUID applicationId, String deviceId,
      String alias) {
    if (StringUtils.hasText(deviceId)) {
      var searchDevice = SafeSearchByDeviceIdDto.builder()
          .applicationId(applicationId)
          .deviceId(UUID.fromString(deviceId))
          .build();
      var device = pushDeviceService.getDevice(searchDevice);
      return device == null ? Collections.emptyList() : List.of(device);
    }

    if (StringUtils.hasText(alias)) {
      return pushService.getDevicesOfAlias(applicationId, alias);
    }
    return Collections.emptyList();
  }

  private void validationSubmitClosedAt(PushRecordEntryMetadata recordEntryMetadata,
      ZonedDateTime now,
      StringBuilder failedReasonBuilder) {
    // record entry 메타 데이터 획득 및 검증
    var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
    if (now.isAfter(submitClosedAt)) {
      failedReasonBuilder.append(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
    }
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, InsertRecordDto>> send(
      List<SendTicketReferencePair<TICKET, InsertRecordDto>> initialRecordParis) {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
        initialRecordParis.parallelStream()
            .map(pair ->
                isAvailableToSend(pair.ticket(), pair.record().status()) ?
                    pair.withRecord(sendRecord(pair.record())) : pair)
            .toList()
    ).join();
  }

  private <TICKET extends RecordTicket> boolean isAvailableToSend(
      final TICKET ticket,
      final PushRecordStatusType status) {
    var recordEntryMetadata = new PushRecordEntryMetadata(
        ticket.productId(),
        ticket.applicationId(),
        ticket.recordEntryId(),
        null,
        null,
        null,
        null,
        null,
        null);
    var scheduledAt = sendMetadataService.getScheduledAt(recordEntryMetadata);

    return status == PushRecordStatusType.REQUEST_ACCEPTED && scheduledAt == null;
  }

  private PushSendResultDto sendRecordWithoutSave(
      final PushRecord record,
      final PushDeviceWithAliasesResult device) {
    var now = ZonedDateTime.now();
    String awsMsgId = null;
    String failedReason = null;
    PushRecordStatusType nextStatus;

    var ableToResend = true;

    try {
      awsMsgId = pushService.sendWithoutSave(record.payload(), device.awsEndpointArn());
      nextStatus = PushRecordStatusType.REQUEST_SUBMITTED;
      ableToResend = false;
    } catch (AwsSnsQuotaExceededException e) {
      nextStatus = PushRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Waiting; ";
    } catch (AwsException e) {
      nextStatus = PushRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Push. record = {} ", record, e);
      nextStatus = PushRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    }

    return PushSendResultDto.builder()
        .productId(record.productId())
        .applicationId(record.applicationId())
        .entryId(record.entryId())
        .recordId(record.recordId())
        .status(nextStatus)
        .timestamp(now)
        .failedReason(failedReason)
        .awsMessageId(awsMsgId)
        .ableToResend(ableToResend)
        .build();
  }

  private InsertRecordDto sendRecord(InsertRecordDto record) {
    String awsMsgId = null;
    String failedReason = null;
    PushRecordStatusType nextStatus;
    var ableToResend = true;

    try {
      var application = adminService.getPushApplication(record.applicationId());

      awsMsgId = pushService.sendWithoutSave(application, record);
      nextStatus = PushRecordStatusType.REQUEST_SUBMITTED;
      ableToResend = false;
    } catch (AwsSnsQuotaExceededException e) {
      nextStatus = PushRecordStatusType.REQUEST_SUBMITTING;
      failedReason = e.getMessage();
    } catch (AwsException e) {
      nextStatus = PushRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Email. createRecord={}", record, e);
      nextStatus = PushRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    }
    var now = ZonedDateTime.now();
    return record.toBuilder()
        .applicationId(record.applicationId())
        .status(nextStatus)
        .awsMessageId(awsMsgId)
        .submittedAt(awsMsgId != null ? now : null)
        .failedReason(failedReason)
        .failedAt(failedReason != null ? now : null)
        .ableToResend(ableToResend)
        .build();
  }

  public List<PushRecordDetailDto> createRecords(List<InsertRecordDto> records) {
    try {
      return pushRecordService.insertRecords(records);
    } catch (Exception e) {
      log.error("Inserting push records failed. count={},. e.message={}", records.size(),
          e.getMessage());
    }
    return null;
  }

  public <TICKET extends RecordTicket> void deleteMetadata(List<TICKET> recordTickets) {
    var recordMetadataList = recordTickets.stream()
        .map(pushRecordTicket -> new PushRecordMetadata(
            pushRecordTicket.productId(),
            pushRecordTicket.applicationId(),
            pushRecordTicket.recordEntryId(),
            pushRecordTicket.collectorId(),
            pushRecordTicket.recordSequence(),
            null,
            null,
            null,
            null
        ))
        .toList();
    sendMetadataService.deleteRecordMetadata(recordMetadataList);
  }

  public <TICKET extends RecordTicket> List<SendTicketReferencePair<TICKET, PushRecordPreEncryptedEntity>> encryptRecords(
      List<SendTicketReferencePair<TICKET, InsertRecordDto>> pairs) {
    return pairs.stream()
        .map(pair -> SendTicketReferencePair.of(pair.ticket(),
            pushRecordService.toEncryptedEntity(pair.record())))
        .toList();
  }

  public <TICKET extends RecordTicket> void putRecordSnapshotMetadata(
      List<SendTicketReferencePair<TICKET, PushRecordPreEncryptedEntity>> pairs) {
    pairs.forEach(pair -> {
      var encryptedEntity = pair.record();
      sendMetadataService.putRecordSnapshotMetadata(
          new PushRecordEntitySnapshotMetadata<>(
              encryptedEntity.getProductId(),
              encryptedEntity.getApplicationId(),
              encryptedEntity.getUniqueKey().getEntryId(),
              encryptedEntity.getUniqueKey().getCollectorId(),
              encryptedEntity.getUniqueKey().getRecordSequence(),
              encryptedEntity
          )
      );
    });
  }

  public List<PushRecordDetailDto> createPreEncryptedRecords(
      List<PushRecordPreEncryptedEntity> entities) {
    try {
      return pushRecordService.createPreEncryptedRecord(entities);
    } catch (Exception e) {
      log.error("Inserting pre-encrypted email records failed. count={}, e.message={}",
          entities.size(), e.getMessage());
    }
    return null;
  }

  public List<PushMessageScheduleDetailDto> createPushMessageSchedules(
      final List<CreatePushMessageScheduleDto> createPushMessageSchedules
  ) {
    return pushScheduleService.createPushScheduleMessages(createPushMessageSchedules);
  }

  public List<Pair<PushScheduleTicket, UpdateRecordStatusDto>> sendScheduleTickets(List<PushScheduleTicket> pushScheduleTickets) {
    return dynamicForkJoinPoolManager.getForkJoinPool().submit(() ->
        pushScheduleTickets.parallelStream()
            .map(scheduleTicket -> Pair.of(scheduleTicket, sendScheduleTicket(scheduleTicket)))
            .toList()
    ).join();
  }

  public UpdateRecordStatusDto sendScheduleTicket(final PushScheduleTicket scheduleTicket) {
    try {
      if (isRetryCountExceeded(scheduleTicket.retryCount())) {
        return makeFailureUpdateRecordStatusDto(scheduleTicket, ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage(), true);
      }

      if (!validateSubmittedAtMarkFailure(scheduleTicket.productId(), scheduleTicket.applicationId(), scheduleTicket.entryId())) {
        return makeFailureUpdateRecordStatusDto(scheduleTicket, PushRecordStatusType.REQUEST_CANCELED, BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
      }

      var pushRecord = getRecord(scheduleTicket.recordId(), scheduleTicket.createdAt());

      int updateCount = pushRecordService.updatePushRecordStatus(pushRecord.recordId(), PushRecordStatusType.REQUEST_ACCEPTED, PushRecordStatusType.REQUEST_SUBMITTING);

      if (updateCount == 0) {
        log.warn("[PushNotifierService#sendScheduleTicket] Push record is not in ACCEPTED status. skip. recordId={}, status={}", scheduleTicket.recordId(), pushRecord.status());
        return null;
      }

      var device = pushService.getDevice(scheduleTicket.applicationId(), pushRecord.deviceId());

      var result = sendRecordWithoutSave(pushRecord, device);

      return UpdateRecordStatusDto.builder()
          .productId(result.productId())
          .entryId(result.entryId())
          .recordId(result.recordId())
          .awsMessageId(result.awsMessageId())
          .status(result.status())
          .timestamp(result.timestamp())
          .failedReason(result.failedReason())
          .ableToResend(result.ableToResend())
          .build();
    } catch (Exception e) {
      return makeFailureUpdateRecordStatusDto(scheduleTicket, e.getMessage(), false);
    }
  }

  public PushRecordDetailDto getRecord(
      final int recordId,
      final ZonedDateTime createdAt
  ) {
    var searchOption = SingleRecordSearchOptions.builder()
        .recordNumber(recordId)
        .from(createdAt.minusHours(1))
        .to(createdAt.plusHours(1))
        .build();

    return pushRecordService.getRecord(searchOption, PredefinedSector.PRIVILEGED_SECTORS);
  }

  public Slice<? extends PushRecordResult> getRecords(final GetPushRecordsDto dto) {
    final var pageRequest = PageRequest.of(dto.page(), dto.size(), Sort.by(Sort.Order.asc("id")));

    return pushRecordService.getRecordsWithZeroOffset(
        dto.applicationId(),
        dto.entryId(),
        dto.recordId(),
        dto.from(),
        dto.to(),
        pageRequest
    );
  }

  private UpdateRecordStatusDto makeFailureUpdateRecordStatusDto(
      final PushScheduleTicket scheduleTicket,
      final String failedReason,
      final Boolean ableToResend
  ) {
    return UpdateRecordStatusDto.builder()
        .entryId(scheduleTicket.entryId())
        .productId(scheduleTicket.productId())
        .recordId(scheduleTicket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(PushRecordStatusType.REQUEST_FAILED)
        .failedReason(failedReason)
        .ableToResend(ableToResend)
        .build();
  }

  private UpdateRecordStatusDto makeFailureUpdateRecordStatusDto(
      final PushScheduleTicket scheduleTicket,
      final PushRecordStatusType status,
      final String failedReason
  ) {
    return UpdateRecordStatusDto.builder()
        .entryId(scheduleTicket.entryId())
        .productId(scheduleTicket.productId())
        .recordId(scheduleTicket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(status)
        .failedReason(failedReason)
        .build();
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

  private boolean validateSubmittedAtMarkFailure(UUID productId, UUID applicationId, UUID entryId) {
    var now = ZonedDateTime.now();
    var recordEntryMetadata = new PushRecordEntryMetadata(
        productId,
        applicationId,
        entryId,
        null,
        null,
        null,
        null,
        null,
        null);
    var submitClosedAt = sendMetadataService.getSubmitClosedAt(recordEntryMetadata);
    if (now.isAfter(submitClosedAt)) {
      return false;
    }

    return true;
  }

  public PushRecordResult updateRecordStatus(UpdateRecordStatusDto statusDto) {
    try {
      return pushService.updateRecordSendResult(statusDto);
    } catch (final HmgNotificationException e) {
      log.error("Update record status failed. updateRecordStatusDto={}",
          statusDto,
          e);
    }
    return null;
  }

  public void deleteMetadataList(List<PushRecordMetadata> pushRecordMetadataList) {
    sendMetadataService.deleteRecordMetadata(pushRecordMetadataList);
  }

  public RecordEntryFetchDto getRecordEntry(final GetPushRecordEntryDto dto) {
    final var safeSearch = SafeSearchBySingleRecordEntryDto.builder()
        .applicationId(dto.applicationId())
        .recordEntryId(dto.entryId())
        .build();

    try {
      final var recordEntry = pushRecordService.getEntry(safeSearch);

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

  public PushRecordResult updateRecordStatus(final PushRecordResendTicket ticket) {
    try {
      log.warn("Updating record status for {}", ticket);
      var updateDto = UpdateRecordStatusDto.builder()
          .productId(ticket.productId())
          .entryId(ticket.entryId())
          .recordId(ticket.recordId())
          .awsMessageId(ticket.awsMessageId())
          .status(ticket.status())
          .timestamp(ZonedDateTime.now())
          .failedReason(ticket.failedReason())
          .ableToResend(ticket.ableToResend())
          .build();

      return pushService.updateRecordSendResult(updateDto);
    } catch (final HmgNotificationException e) {
      log.error(
          "Update record status failed. recordId={}, applicationId={}",
          ticket.recordId(),
          ticket.applicationId(),
          e
      );
    }

    return null;
  }

  public PushRecordDetailDto createRecord(CreatePushRecordDto createRecord) {
    try {
      return pushRecordService.createRecord(createRecord);
    } catch (Exception e) {
      log.error("Inserting push record failed. e.message={}", e.getMessage());
    }
    return null;
  }

  public PushSendResultDto resend(final PushRecord record) {
    var device = pushService.getDevice(record.applicationId(), record.deviceId());
    return sendRecordWithoutSave(record, device);
  }

}
