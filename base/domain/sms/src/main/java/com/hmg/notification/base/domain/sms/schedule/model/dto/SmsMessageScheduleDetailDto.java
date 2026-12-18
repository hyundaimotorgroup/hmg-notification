package com.hmg.notification.base.domain.sms.schedule.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsMessageScheduleDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    SmsScheduledStatusType status,
    ZonedDateTime scheduledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
