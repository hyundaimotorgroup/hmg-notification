package com.hmg.notification.integration.consumer.email.service;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSesQuotaExceededException;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordEntryMetadata;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import jakarta.validation.ConstraintViolationException;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkClientException;

@Slf4j
@Primary
@Profile("mock")
@Component
public class MockEmailNotifierService extends EmailNotifierService {

  private final AdminService adminService;

  public MockEmailNotifierService(
      AdminService adminService,
      EmailService emailService,
      SendMetadataService sendMetadataService,
      EmailRecordService recordService,
      EmailScheduleService emailScheduleService,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager,
      EmailTemplateService emailTemplateService) {
    super(adminService, emailService, sendMetadataService, recordService, emailScheduleService, dynamicForkJoinPoolManager, emailTemplateService);
    this.adminService = adminService;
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
    var createRecord = super.buildCreateRecord(
        productId,
        applicationId,
        recordEntryId,
        collectorId,
        recordSequence,
        toEmail,
        toName,
        parameters,
        requestedAt);
    var recordEntryMetadata = new EmailRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null);
    return createRecord.toBuilder()
        .dryRun(sendMetadataService.getDryRun(recordEntryMetadata))
        .build();
  }

  @Override
  protected CreateRecordDto sendRecord(CreateRecordDto createRecord) {
    String awsMsgId = null;
    String failedReason = null;
    EmailRecordStatusType nextStatus;

    final var application = adminService.getEmailApplication(createRecord.applicationId());

    try {
      awsMsgId = emailService.sendWithoutSave(
          application,
          createRecord.entryId(),
          Long.valueOf(String.format("%d%d", createRecord.collectorId(), createRecord.recordSequence())),
          createRecord.fromEmail(),
          createRecord.fromName(),
          createRecord.toEmail(),
          createRecord.toName(),
          createRecord.subject(),
          createRecord.text(),
          createRecord.html(),
          createRecord.deliveryType(),
          createRecord.contents(),
          createRecord.attachments(),
          createRecord.dryRun()
      );
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTED;
    } catch (AwsSesQuotaExceededException e) {
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Waiting; ";
    } catch (AwsException e) {
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = e.getMessage();
    } catch (SdkClientException e) {
      log.error("SdkClientException occurred - Sending Email. createRecord={}", createRecord, e);
      nextStatus = EmailRecordStatusType.REQUEST_SUBMITTING;
      failedReason = "CSP Error; ";
    } catch (ConstraintViolationException e) {
      nextStatus = EmailRecordStatusType.REQUEST_FAILED;
      failedReason = "Error; Invalid email format";
    } catch (Exception e) {
      log.error("Unknown exception occurred - Sending Email. createRecord={}", createRecord, e);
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
}
