package com.hmg.notification.integration.api.admin.model.communication.webhook;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record WebhookEndpointResponse(
    Integer endpointId,
    String productId,
    String eventType,
    String url,
    Boolean enabled,
    String createdBy,
    ZonedDateTime createdAt,
    String updatedBy,
    ZonedDateTime updateAt
) {

}
