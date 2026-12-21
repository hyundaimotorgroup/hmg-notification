package com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import java.util.UUID;

public interface WhatsAppWebhookEndpoint {

  Integer endpointId();

  WhatsAppWebhookEventType eventType();

  UUID productId();

  String url();

  Boolean enabled();

}
