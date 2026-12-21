package com.hmg.notification.integration.api.admin.model.communication.whatsapp.record;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.integration.api.admin.config.privacy.Masking;
import com.hmg.notification.integration.api.admin.config.privacy.MaskingType;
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
