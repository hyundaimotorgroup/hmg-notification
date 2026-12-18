package com.hmg.notification.integration.api.sms.model.communication.setting.webhook;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import jakarta.validation.constraints.NotNull;

public record RegisterEndpointRequest(@NotNull SmsWebhookEventType eventType, @NotNull String url) {

}
