package com.hmg.notification.base.common.dto.push.model.template;


import org.json.JSONObject;

public interface PushPayloadTransformer {

  JSONObject toApns();

  JSONObject toGcm();

  default JSONObject toGcm(Boolean useGcmSystemFieldsForCommon) {
    return toGcm();
  }

  String toDefault();

}
