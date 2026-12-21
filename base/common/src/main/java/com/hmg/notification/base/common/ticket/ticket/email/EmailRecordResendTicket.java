package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecord;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordAttachment;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.base.common.ticket.ticket.RecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.With;

@Builder(access = AccessLevel.PRIVATE)
public record EmailRecordResendTicket(
    @With Integer recordId,
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long bulkRecordNumber,
    Integer payloadId,
    UUID templateId,
    String templateName,
    String toEmail,
    String toName,
    String fromEmail,
    String fromName,
    String locale,
    String subject,
    String text,
    String html,
    @With EmailRecordStatusType status,
    EmailDeliveryType deliveryType,
    String resultCode,
    String primaryDeliveryFailedType,
    String secondaryDeliveryFailedType,
    @With String failedReason,
    @With Boolean ableToResend,
    @With String awsMessageId,
    AwsSesNotificationType eventType,
    List<? extends EmailRecordAttachment> attachments,
    Boolean dryRun,
    ZonedDateTime submitClosedAt,
    ZonedDateTime openedAt,
    ZonedDateTime failedAt,
    @With Long retryCount
) implements EmailRecord, RecordResendTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.EMAIL_RECORD_RESEND;

  @Override
  public UUID recordEntryId() {
    return entryId;
  }

  @Override
  public Long collectorId() {
    if (bulkRecordNumber == null)
      return null;
    String value = bulkRecordNumber.toString();
    return Long.valueOf(value.substring(0,13));
  }

  @Override
  public Long recordSequence() {
    if (bulkRecordNumber == null)
      return null;
    String value = bulkRecordNumber.toString();
    return Long.valueOf(value.substring(13));
  }

  @Override
  public String getTopic(DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public static EmailRecordResendTicket of(
      final EmailRecord record,
      final UUID newEntryId,
      final Boolean dryRun,
      final ZonedDateTime submitClosedAt
      ) {
    return EmailRecordResendTicket.builder()
        .recordId(record.recordId())
        .productId(record.productId())
        .applicationId(record.applicationId())
        .entryId(newEntryId)
        .bulkRecordNumber(record.bulkRecordNumber())
        .payloadId(record.payloadId())
        .templateId(record.templateId())
        .templateName(record.templateName())
        .toEmail(record.toEmail())
        .toName(record.toName())
        .fromEmail(record.fromEmail())
        .fromName(record.fromName())
        .subject(record.subject())
        .text(record.text())
        .html(record.html())
        .locale(record.locale())
        .status(EmailRecordStatusType.REQUEST_ACCEPTED)
        .deliveryType(record.deliveryType())
        .resultCode(null)
        .primaryDeliveryFailedType(null)
        .secondaryDeliveryFailedType(null)
        .eventType(record.eventType())
        .attachments(record.attachments())
        .dryRun(dryRun)
        .submitClosedAt(submitClosedAt)
        .openedAt(record.openedAt())
        .retryCount(0L)
        .build();
  }

  public EmailRecordResendTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
