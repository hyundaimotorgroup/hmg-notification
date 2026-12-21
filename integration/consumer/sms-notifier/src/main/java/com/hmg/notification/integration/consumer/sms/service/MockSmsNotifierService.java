package com.hmg.notification.integration.consumer.sms.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.sms.NhnSmsClient;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.backends.sms.model.nhn.Recipient;
import com.hmg.notification.backends.sms.model.nhn.SendLmsRequest;
import com.hmg.notification.backends.sms.model.nhn.SendSmsRequest;
import com.hmg.notification.integration.consumer.sms.model.PhoneNumberBasedRecordIdentifierDto;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Slf4j
@Primary
@Profile("mock")
@Component
public class MockSmsNotifierService extends SmsNotifierService {

  public MockSmsNotifierService(
      AdminService adminService,
      SmsService smsService,
      SendMetadataService sendMetadataService,
      SmsRecordService recordService,
      SmsScheduleService smsScheduleService,
      NhnSmsClient nhnSmsClient,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    super(adminService, smsService, sendMetadataService, recordService, smsScheduleService, nhnSmsClient, dynamicForkJoinPoolManager);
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
    var createRecord = super.buildCreateRecord(
        productId,
        applicationId,
        recordEntryId,
        billingKey,
        collectorId,
        recordSequence,
        receiverNumber,
        parameters,
        requestedAt);
    var recordEntryMetadata = new SmsRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null, null);
    return createRecord.toBuilder()
        .dryRun(sendMetadataService.getDryRun(recordEntryMetadata))
        .build();
  }

  protected CreateSmsRecordDto sendRecord(CreateSmsRecordDto createRecord) {
    if (!createRecord.dryRun()) {
      return super.sendRecord(createRecord);
    }
    PhoneNumberBasedRecordIdentifier recordIdentifier = null;
    String failedReason = null;
    SmsRecordStatusType nextStatus;
    try {
      recordIdentifier = switch (createRecord.type()) {
        case SMS -> {
          log.debug("(dry-run) Sending SMS. recordEntryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(),
              createRecord.recordSequence());
          var sendResponse = nhnSmsClient.sendSms(
              SendSmsRequest.builder()
                  .sendNo(createRecord.senderNumber())
                  .recipientList(List.of(Recipient.of(createRecord.recipientNumber())))
                  .body(createRecord.body())
                  .build(),
              true);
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
          log.debug("(dry-run) Sending LMS. recordEntryId={} collectorId={} recordSequence={}", createRecord.entryId(), createRecord.collectorId(),
              createRecord.recordSequence());
          var sendResponse = nhnSmsClient.sendLms(
              SendLmsRequest.builder()
                  .sendNo(createRecord.senderNumber())
                  .recipientList(List.of(Recipient.of(createRecord.recipientNumber())))
                  .title(createRecord.title())
                  .body(createRecord.body())
                  .build(),
              true);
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
      nextStatus = SmsRecordStatusType.DRY_RUN;
    } catch (NhnCloudException e) {
      nextStatus = SmsRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (RestClientException e) {
      log.error("(dry-run) RestClientException occurred - Sending SMS. createRecord={}", createRecord, e);
      nextStatus = SmsRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (Exception e) {
      log.error("(dry-run) Unknown exception occurred - Sending SMS. createRecord={}", createRecord, e);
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
}
