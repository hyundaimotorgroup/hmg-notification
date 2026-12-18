package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordAttachment;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordResendTicket;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record CreateEmailRecordDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequenceId,
    UUID templateId,
    String templateName,
    Integer payloadId,
    String senderEmail,
    String senderName,
    String recipientEmail,
    String recipientName,
    String locale,
    String subject,
    String text,
    String html,
    EmailRecordStatusType status,
    EmailDeliveryType deliveryType,
    String awsMessageId,
    List<? extends EmailRecordAttachment> attachments,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime failedAt,
    AwsSesNotificationType eventType,
    String failedReason,
    Boolean ableToResend,
    Boolean dryRun
) {

  public static CreateEmailRecordDto of(final EmailRecordResendTicket ticket) {
    return new CreateEmailRecordDto(
        ticket.productId(),
        ticket.applicationId(),
        ticket.entryId(),
        ticket.collectorId(),
        ticket.recordSequence(),
        ticket.templateId(),
        ticket.templateName(),
        ticket.payloadId(),
        ticket.toEmail(),
        ticket.toName(),
        ticket.fromEmail(),
        ticket.fromName(),
        ticket.locale(),
        ticket.subject(),
        ticket.text(),
        ticket.html(),
        EmailRecordStatusType.REQUEST_ACCEPTED,
        ticket.deliveryType(),
        null,
        ticket.attachments(),
        ZonedDateTime.now(),
        null,
        null,
        ticket.eventType(),
        null,
        null,
        ticket.dryRun()
    );
  }

}
