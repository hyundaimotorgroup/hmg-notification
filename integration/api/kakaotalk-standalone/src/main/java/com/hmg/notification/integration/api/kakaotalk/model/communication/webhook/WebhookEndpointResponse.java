package com.hmg.notification.integration.api.kakaotalk.model.communication.webhook;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record WebhookEndpointResponse(
    Integer endpointId,
    KakaotalkWebhookEventType eventType,
    String url,
    Boolean enabled,
    String createdBy,
    ZonedDateTime createdAt,
    String updatedBy,
    ZonedDateTime updateAt
) {

}
