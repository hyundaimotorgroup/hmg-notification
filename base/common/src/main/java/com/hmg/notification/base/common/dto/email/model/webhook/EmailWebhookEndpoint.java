package com.hmg.notification.base.common.dto.email.model.webhook;

import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import java.util.UUID;

public interface EmailWebhookEndpoint {

  Integer endpointId();

  EmailWebhookEventType eventType();

  UUID productId();

  String url();

  Boolean enabled();

}
