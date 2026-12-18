package com.hmg.notification.integration.api.kakaotalk.model.communication.webhook;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;

public record RegisterEndpointRequest(KakaotalkWebhookEventType eventType, String url) {

}
