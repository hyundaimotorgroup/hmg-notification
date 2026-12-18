package com.hmg.notification.integration.api.admin.model.communication.rcs.record;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.integration.api.admin.config.privacy.Masking;
import com.hmg.notification.integration.api.admin.config.privacy.MaskingType;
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
