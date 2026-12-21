package com.hmg.notification.integration.api.email.model.communication.webhook;

import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import jakarta.validation.constraints.NotNull;

public record RegisterEndpointRequest(@NotNull EmailWebhookEventType eventType, @NotNull String url) {

}
