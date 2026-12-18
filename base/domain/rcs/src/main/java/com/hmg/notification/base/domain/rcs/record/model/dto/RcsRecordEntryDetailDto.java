package com.hmg.notification.base.domain.rcs.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsRecordEntryDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    String templateName,
    String trackingKey,
    RcsMessageMode messageMode,
    RcsVendorTarget vendorTarget,
    SendType sendType,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements RcsRecordEntryResult {

}