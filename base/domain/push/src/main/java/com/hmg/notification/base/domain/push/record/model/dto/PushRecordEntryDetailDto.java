package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordEntryDetailDto(
    UUID productId,
    UUID entryId,
    SendType sendType,
    UUID applicationId,
    UUID templateId,
    String templateName,
    ZonedDateTime publishedAt,
    String publishedBy,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    UUID resentByRecordId,
    String resendStatus)
    implements PushRecordEntryResult {

}
