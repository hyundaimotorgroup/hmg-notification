package com.hmg.notification.base.common.dto.push.model.template;

import java.util.UUID;

public interface PushTemplatePayload extends PushPayload {

  UUID entryId();

  UUID productId();

  Integer payloadId();

  String locale();

  String apnsPayload();

  String gcmPayload();

  String defaultPayload();
}
