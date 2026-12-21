package com.hmg.notification.base.common.dto.email.model.template;

import java.util.Map;

public interface EmailTemplatePayloadsResult extends EmailTemplateEntryResult {

  Map<String, ? extends EmailTemplatePayloadResult> payloads();
}
