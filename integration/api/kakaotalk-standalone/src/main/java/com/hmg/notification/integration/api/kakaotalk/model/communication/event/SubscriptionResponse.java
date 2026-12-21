package com.hmg.notification.integration.api.kakaotalk.model.communication.event;

import java.time.ZonedDateTime;
import java.util.UUID;

public record SubscriptionResponse(
    Integer id,
    UUID productId,
    String notificationType,
    String eventType,
    String groupId,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
