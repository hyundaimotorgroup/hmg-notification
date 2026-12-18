package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordResendTicket;
import com.hmg.notification.base.domain.email.record.RecordUniqueKey;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record CreateRecordDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    UUID templateId,
    Integer payloadId,
    String templateName,
    String fromEmail,
    String fromName,
    String toEmail,
    String toName,
    String subject,
    String text,
    String html,
    String locale,
    EmailDeliveryType deliveryType,
    List<? extends EmailPayloadAttachment> attachments,
    List<? extends EmailPayloadAttachment> contents,
    EmailRecordStatusType status,
    ZonedDateTime requestedAt,
    String awsMessageId,
    ZonedDateTime submittedAt,
    String failedReason,
    ZonedDateTime failedAt,
    Boolean ableToResend,
    Boolean dryRun) {

  public static CreateRecordDto of(EmailRecordResendTicket ticket) {
    return new CreateRecordDto(
        ticket.productId(),
        ticket.applicationId(),
        ticket.entryId(),
        ticket.collectorId(),
        ticket.recordSequence(),
        ticket.templateId(),
        ticket.payloadId(),
        ticket.templateName(),
        ticket.fromEmail(),
        ticket.fromName(),
        ticket.toEmail(),
        ticket.toName(),
        ticket.subject(),
        ticket.text(),
        ticket.html(),
        ticket.locale(),
        ticket.deliveryType(),
        ticket.attachments(),
        null,
        EmailRecordStatusType.REQUEST_ACCEPTED,
        ZonedDateTime.now(),
        null,
        null,
        null,
        null,
        null,
        ticket.dryRun()
    );
  }

  public RecordUniqueKey getUniqueKey() {
    return entryId != null
        ? new RecordUniqueKey(entryId, collectorId, recordSequence)
        : null;
  }
}
