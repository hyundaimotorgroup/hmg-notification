package com.hmg.notification.base.domain.whatsapp.schedule.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.schedule.WhatsAppMessageScheduleResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppMessageScheduleDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    WhatsAppScheduledStatusType status,
    ZonedDateTime scheduledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppMessageScheduleResult {

}
