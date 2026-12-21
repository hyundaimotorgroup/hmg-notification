package com.hmg.notification.integration.api.admin.model.communication.webhook;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import jakarta.validation.constraints.NotNull;

public record RegisterEndpointRequest(
    @NotNull
    @Enum(message = "[Request Body] {eventType} must be one of { MESSAGE_DELIVERY_FEEDBACK, MESSAGE_SEEN_FEEDBACK, MESSAGE_CLICK_FEEDBACK, MESSAGE_INBOUND_FEEDBACK }", clazz = WhatsAppWebhookEventType.class)
    String eventType,
    @NotNull String url
) {

}
