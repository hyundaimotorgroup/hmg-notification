package com.hmg.notification.base.domain.email.schedule.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailMessageScheduleDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    EmailScheduledStatusType status,
    ZonedDateTime scheduledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
