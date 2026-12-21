package com.hmg.notification.base.common.dto.sms.model.template;

import java.util.Map;

public interface SmsTemplateWithPayloadsResult extends SmsTemplateEntryResult {

  Map<Integer, ? extends SmsTemplatePayloadResult> payloads();
}
