package com.hmg.notification.base.domain.push.schedule.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushMessageScheduleDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    PushScheduledStatusType status,
    ZonedDateTime scheduledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
