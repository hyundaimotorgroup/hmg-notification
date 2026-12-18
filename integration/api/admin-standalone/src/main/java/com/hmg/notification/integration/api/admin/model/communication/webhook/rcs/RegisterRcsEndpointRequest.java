package com.hmg.notification.integration.api.admin.model.communication.webhook.rcs;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import jakarta.validation.constraints.NotNull;

public record RegisterRcsEndpointRequest(
    @NotNull
    @Enum(message = "[Request Body] {eventType} must be one of { MESSAGE_DELIVERY_FEEDBACK, MESSAGE_SEEN_FEEDBACK, MESSAGE_INBOUND_FEEDBACK}", clazz = RcsWebhookEventType.class)
    String eventType,
    @NotNull String url
) {

}
