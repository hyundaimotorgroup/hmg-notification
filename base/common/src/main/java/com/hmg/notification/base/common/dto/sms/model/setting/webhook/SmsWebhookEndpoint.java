package com.hmg.notification.base.common.dto.sms.model.setting.webhook;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import java.util.UUID;

public interface SmsWebhookEndpoint {

  Integer endpointId();

  SmsWebhookEventType eventType();

  UUID productId();

  String url();

  Boolean enabled();

}
