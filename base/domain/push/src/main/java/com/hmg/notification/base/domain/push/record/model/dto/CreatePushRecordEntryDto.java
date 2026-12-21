package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordEntryResendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreatePushRecordEntryDto(
    UUID productId,
    UUID entryId,
    UUID applicationId,
    SendType sendType,
    UUID templateId,
    String templateName,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    UUID originalRecordId,
    String resendStatus) {


  public static CreatePushRecordEntryDto resendOf(
      final PushRecordEntryResendTicket ticket,
      final SendType sendType,
      final UUID templateId,
      final String templateName,
      final String resendStatus
  ) {
    return CreatePushRecordEntryDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.newRecordEntryId())
        .templateId(templateId)
        .templateName(templateName)
        .sendType(sendType)
        .publishedAt(ticket.publishedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .scheduledAt(null)
        .resendStatus(resendStatus)
        .originalRecordId(ticket.originalRecordEntryId())
        .build();
  }
}
