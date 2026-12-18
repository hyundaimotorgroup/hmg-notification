package com.hmg.notification.integration.api.sms.model.communication.setting.webhook;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record WebhookEndpointResponse(
    Integer endpointId,
    SmsWebhookEventType eventType,
    String url,
    Boolean enabled,
    String createdBy,
    ZonedDateTime createdAt,
    String updatedBy,
    ZonedDateTime updateAt
) {

}
