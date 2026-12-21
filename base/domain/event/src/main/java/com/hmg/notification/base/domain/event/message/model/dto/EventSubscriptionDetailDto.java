package com.hmg.notification.base.domain.event.message.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.common.dto.event.model.EventSubscriptionResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EventSubscriptionDetailDto(
    Integer id,
    UUID productId,
    NotificationType notificationType,
    EventSubscriptionType eventType,
    String groupId,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements EventSubscriptionResult {

}
