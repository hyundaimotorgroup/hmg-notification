package com.hmg.notification.base.common.dto.kakaotalk.model.webhook;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import java.util.UUID;

public interface KakaotalkWebhookEndpoint {

  Integer endpointId();

  UUID productId();

  KakaotalkWebhookEventType eventType();

  String url();

  Boolean enabled();

}
