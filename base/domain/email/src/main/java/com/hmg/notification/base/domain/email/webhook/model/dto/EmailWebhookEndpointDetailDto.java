package com.hmg.notification.base.domain.email.webhook.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import com.hmg.notification.base.common.dto.email.model.webhook.EmailWebhookEndpointResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailWebhookEndpointDetailDto(
    Integer endpointId,
    UUID productId,
    EmailWebhookEventType eventType,
    String url,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements EmailWebhookEndpointResult {

}
