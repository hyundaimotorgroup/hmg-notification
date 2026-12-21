package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordEntryDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    String senderEmail,
    UUID templateId,
    String templateName,
    ZonedDateTime publishedAt,
    String publishedBy,
    String resendStatus,
    UUID resentByRecordId,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements EmailRecordEntryResult {

}
