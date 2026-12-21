package com.hmg.notification.base.domain.kakaotalk.webhook.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import com.hmg.notification.base.common.dto.kakaotalk.model.webhook.KakaotalkWebhookEndpointResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkWebhookEndpointDetailDto(
    Integer endpointId,
    UUID productId,
    KakaotalkWebhookEventType eventType,
    String url,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements KakaotalkWebhookEndpointResult {

}
