package com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;

public record GetRcsRecordMaskedSingleResponse(
    UUID recordEntryId,
    Long recordNumber,
    String senderNumber,
    @Masking(type = MaskingType.PHONE_NUMBER) String recipientNumber,
    UUID templateId,
    String templateName,
    String trackingKey,
    String idempotencyKey,
    RcsRecordStatusType status,
    ZonedDateTime submittedAt,
    ZonedDateTime requestedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    ZonedDateTime seenAt,
    ZonedDateTime createdAt,
    String createdBy,
    String failedReason
) {

}