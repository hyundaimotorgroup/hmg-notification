package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryResendTicket;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateSmsRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    MessageSizeLimitPolicy messageSizeLimitPolicy,
    String senderNumber,
    UUID templateId,
    String templateName,
    SmsType type,
    SmsDeliveryType deliveryType,
    String optOutNumber,
    SmsOptOutType optOutType,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    UUID originalRecordId,
    String resendStatus) {

  public static CreateSmsRecordEntryDto of(
      final SmsRecordEntryResendTicket ticket,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final SendType sendType,
      final UUID templateId,
      final String templateName,
      final String senderNumber,
      final SmsType type,
      final SmsDeliveryType deliveryType,
      final String optOutNumber,
      final SmsOptOutType optOutType,
      final String resendStatus) {
    return CreateSmsRecordEntryDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.newRecordEntryId())
        .originalRecordId(ticket.originalRecordEntryId())
        .templateId(templateId)
        .templateName(templateName)
        .type(type)
        .senderNumber(senderNumber)
        .deliveryType(deliveryType)
        .optOutNumber(optOutNumber)
        .optOutType(optOutType)
        .publishedAt(ticket.publishedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .scheduledAt(null) // 예약발송의 재발송은 즉시발송으로 하는지?
        .messageSizeLimitPolicy(messageSizeLimitPolicy)
        .sendType(sendType)
        .resendStatus(resendStatus)
        .build();
  }

}
