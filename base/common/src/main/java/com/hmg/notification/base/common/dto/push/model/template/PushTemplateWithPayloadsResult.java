package com.hmg.notification.base.common.dto.push.model.template;

import java.util.Map;

public interface PushTemplateWithPayloadsResult extends PushTemplateEntryResult {

  Map<String, ? extends PushTemplatePayloadResult> localizedPayloads();
}
