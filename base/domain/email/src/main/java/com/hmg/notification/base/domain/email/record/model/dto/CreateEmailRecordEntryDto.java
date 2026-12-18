package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryResendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateEmailRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    String senderEmail,
    UUID templateId,
    String templateName,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    UUID originalEntryId,
    String resendStatus) {

  public static CreateEmailRecordEntryDto resendOf(
      EmailRecordEntryResendTicket ticket,
      SendType sendType,
      String senderEmail,
      UUID templateId,
      String templateName,
      String resendStatus
  ) {
    return CreateEmailRecordEntryDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.newRecordEntryId())
        .originalEntryId(ticket.originalRecordEntryId())
        .sendType(sendType)
        .senderEmail(senderEmail)
        .templateId(templateId)
        .templateName(templateName)
        .publishedAt(ticket.publishedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .scheduledAt(null)
        .resendStatus(resendStatus)
        .build();
  }
}
