package com.hmg.notification.base.domain.rcs.setting.webhook.model.dto;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.dto.rcs.model.setting.RcsWebhookEndpointResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsWebhookDetailDto(
    Integer endpointId,
    RcsWebhookEventType eventType,
    UUID productId,
    String url,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements RcsWebhookEndpointResult {

}
