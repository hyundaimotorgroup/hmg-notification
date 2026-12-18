package com.hmg.notification.base.domain.whatsapp.setting.webhook.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook.WhatsAppWebhookEndpointResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppWebhookEndpointDetailDto(
    Integer endpointId,
    UUID productId,
    WhatsAppWebhookEventType eventType,
    String url,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppWebhookEndpointResult {

}
