package com.hmg.notification.integration.consumer.email.service;

import static com.hmg.notification.integration.consumer.email.service.EmailNotifierService.BULK_SUBMIT_CLOSED_EXCEPTION;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.ticket.email.EmailScheduleTicket;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.EmailPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplatePayloadDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmailNotifierServiceTest {

  private final AdminService adminService;
  protected final EmailService emailService;
  private final EmailRecordService recordService;
  private final EmailScheduleService emailScheduleService;
  protected final SendMetadataService sendMetadataService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;
  private final EmailTemplateService emailTemplateService;
  private final EmailNotifierService emailNotifierService;

  EmailNotifierServiceTest() {
    this.adminService = mock(AdminService.class);
    this.emailService = mock(EmailService.class);
    this.recordService = mock(EmailRecordService.class);
    this.emailScheduleService = mock(EmailScheduleService.class);
    this.sendMetadataService = mock(SendMetadataService.class);
    this.emailTemplateService = mock(EmailTemplateService.class);
    this.dynamicForkJoinPoolManager = mock(DynamicForkJoinPoolManager.class);
    this.emailNotifierService = new EmailNotifierService(adminService, emailService, sendMetadataService, recordService, emailScheduleService, dynamicForkJoinPoolManager,
        emailTemplateService);
  }

  @Test
  void sendScheduled() {
    var applicationId = UUID.randomUUID();
    var application = EmailApplicationDetailDto.builder()
        .fromArn("arn")
        .applicationId(applicationId)
        .build();
    var emailRecord = EmailRecordDetailDto.builder()
        .productId(UUID.randomUUID())
        .applicationId(applicationId)
        .fromEmail("from@example.com")
        .fromName("fromName")
        .toEmail("abc@example.com")
        .toName("toName")
        .subject("subject")
        .text("text")
        .html("<html></html>")
        .collectorId(1L)
        .recordSequence(1L)
        .build();
    var payload = EmailTemplatePayloadDetailDto.builder().build();
    var awsMessageId = "awsMessageId";

    when(adminService.getEmailApplication(applicationId)).thenReturn(application);
    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().plusDays(1));
    when(emailService.sendWithoutSave(
        application,
        emailRecord.entryId(),
        Long.valueOf(String.format("%d%d", emailRecord.collectorId(), emailRecord.recordSequence())),
        emailRecord.fromEmail(),
        emailRecord.fromName(),
        emailRecord.toEmail(),
        emailRecord.toName(),
        emailRecord.subject(),
        emailRecord.text(),
        emailRecord.html(),
        emailRecord.deliveryType(),
        payload.contents(),
        payload.attachments())).thenReturn(awsMessageId);

    var result = emailNotifierService.sendRecord(emailRecord, payload);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(EmailRecordStatusType.REQUEST_SUBMITTED);
    Assertions.assertThat(result.failedReason()).isNull();
    Assertions.assertThat(result.awsMessageId()).isEqualTo(awsMessageId);
  }

  @Test
  void sendScheduleTicket() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var contents = List.of(
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test1.jpg")
            .location("test1.jpg/location/s3/object/key")
            .build(),
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test2.png")
            .location("test2.png/location/s3/object/key")
            .build()
    );
    var applicationId = UUID.randomUUID();
    var application = EmailApplicationDetailDto.builder()
        .applicationId(applicationId)
        .build();
    var emailRecord = EmailRecordDetailDto.builder()
        .productId(UUID.randomUUID())
        .applicationId(applicationId)
        .fromEmail("from@example.com")
        .fromName("fromName")
        .toEmail("abc@example.com")
        .toName("toName")
        .subject("subject")
        .text("text")
        .html("<html></html>")
        .collectorId(1L)
        .recordSequence(1L)
        .build();
    var payload = EmailTemplatePayloadDetailDto.builder()
        .contents(contents)
        .build();
    var awsMessageId = "awsMessageId";

    when(adminService.getEmailApplication(applicationId)).thenReturn(application);
    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().plusDays(1));
    when(recordService.getRecord(any(), any())).thenReturn(emailRecord);
    when(recordService.updateEmailRecordStatus(any(), any(), any())).thenReturn(1);
    when(emailTemplateService.getPayload(any(SafeSearchByTemplatePayloadDto.class))).thenReturn(payload);
    when(emailService.sendWithoutSave(
        application,
        emailRecord.entryId(),
        Long.valueOf(String.format("%d%d", emailRecord.collectorId(), emailRecord.recordSequence())),
        emailRecord.fromEmail(),
        emailRecord.fromName(),
        emailRecord.toEmail(),
        emailRecord.toName(),
        emailRecord.subject(),
        emailRecord.text(),
        emailRecord.html(),
        emailRecord.deliveryType(),
        payload.contents(),
        payload.attachments())).thenReturn(awsMessageId);

    var result = emailNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(EmailRecordStatusType.REQUEST_SUBMITTED);
    Assertions.assertThat(result.failedReason()).isNull();
    Assertions.assertThat(result.awsMessageId()).isEqualTo(awsMessageId);
  }

  @Test
  @DisplayName("submitClosedAt 초과하여 발송한 경우")
  void sendScheduleTicketOverSubmitClosedAt() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();

    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().minusDays(1));

    var result = emailNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(EmailRecordStatusType.REQUEST_CANCELED);
    Assertions.assertThat(result.failedReason()).isEqualTo(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
    Assertions.assertThat(result.awsMessageId()).isNull();
  }

  @Test
  @DisplayName("retryCount 초과하여 발송한 경우")
  void sendScheduleTicketOverRetryCount() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .retryCount(5L)
        .build();

    var result = emailNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(EmailRecordStatusType.REQUEST_FAILED);
    Assertions.assertThat(result.failedReason()).isEqualTo(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage());
    Assertions.assertThat(result.awsMessageId()).isNull();
  }
}