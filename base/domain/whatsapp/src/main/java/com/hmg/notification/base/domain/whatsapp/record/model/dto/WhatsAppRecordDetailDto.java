package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppRecordDetailDto(
    Long recordId,
    UUID productId,
    UUID applicationId,
    String trackingKey,
    String idempotencyKey,
    UUID entryId,
    Long globalUniqueId,
    UUID templateId,
    String templateName,
    WhatsAppMessageMode messageMode,
    String sender,
    String recipientNumber,
    Integer countryCode,
    WhatsAppRecordStatusType status,
    WhatsAppTargetType vendorTarget,
    String vendorRequestId,
    String vendorMessageId,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    ZonedDateTime seenAt,
    String vendorResultCode,
    String vendorResultStatus,
    Long totalMessageParts,
    BigDecimal totalMessagePrice,
    String failedReason,
    Boolean ableToResend,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppRecordResult {

  public static WhatsAppRecordDetailDto sampleForWebhookValidation(final UUID productId) {
    return WhatsAppRecordDetailDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .templateId(UUID.randomUUID())
        .status(WhatsAppRecordStatusType.DELIVERED)
        .sender("15771577")
        .recipientNumber("01012341234")
        .requestedAt(ZonedDateTime.now())
        .submittedAt(ZonedDateTime.now())
        .deliveredAt(ZonedDateTime.now())
        .failedAt(ZonedDateTime.now())
        .seenAt(ZonedDateTime.now())
        .idempotencyKey("idempotencyKey")
        .trackingKey("trackingKey")
        .build();
  }
}
