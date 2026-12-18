package com.hmg.notification.base.domain.sms.setting.webhook.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import com.hmg.notification.base.common.dto.sms.model.setting.webhook.SmsWebhookEndpointResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsWebhookEndpointDetailDto(
    Integer endpointId,
    UUID productId,
    SmsWebhookEventType eventType,
    String url,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements SmsWebhookEndpointResult {

}
