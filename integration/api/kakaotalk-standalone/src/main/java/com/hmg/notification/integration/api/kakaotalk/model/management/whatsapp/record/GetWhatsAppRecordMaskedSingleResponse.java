package com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;

public record GetWhatsAppRecordMaskedSingleResponse(
    UUID recordEntryId,
    Long recordNumber,
    String senderNumber,
    @Masking(type = MaskingType.PHONE_NUMBER) String recipientNumber,
    UUID templateId,
    String templateName,
    String trackingKey,
    String idempotencyKey,
    ZonedDateTime submittedAt,
    ZonedDateTime requestedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime seenAt,
    ZonedDateTime createdAt,
    ZonedDateTime failedAt,
    String createdBy,
    WhatsAppRecordStatusType status,
    String failedReason) {

}