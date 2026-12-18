package com.hmg.notification.base.common.dto.push.model.template;

public interface PushPayloadWithCommon extends PushPayload, PushPayloadTransformer {

  // TODO: Must be moved to PushPayload interface.
  PushCommonPayload commonPayload();

}
