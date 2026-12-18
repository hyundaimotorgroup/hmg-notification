package com.hmg.notification.base.common.dto.rcs.model.setting;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import java.util.UUID;

public interface RcsWebhookEndpoint {

  Integer endpointId();

  RcsWebhookEventType eventType();

  UUID productId();

  String url();

  Boolean enabled();
}
