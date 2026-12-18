package com.hmg.notification.integration.api.email.model.communication.webhook;

import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record WebhookEndpointResponse(
    Integer endpointId,
    EmailWebhookEventType eventType,
    String url,
    Boolean enabled,
    String createdBy,
    ZonedDateTime createdAt,
    String updatedBy,
    ZonedDateTime updateAt
) {

}
