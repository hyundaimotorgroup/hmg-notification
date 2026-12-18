package com.hmg.notification.backends.push.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordEntryResultDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    PushMessageMode methodKey,
    String methodValue,
    ZonedDateTime publishedAt,
    UUID templateId,
    String templateName,
    String publishedBy,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    UUID resentByRecordId,
    String resendStatus
    )
    implements PushRecordEntryResult {

}
