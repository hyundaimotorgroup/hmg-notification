package com.hmg.notification.base.common.dto.push.model.template;


public interface PushPayload {

  String apnsPayload();

  String gcmPayload();

  String defaultPayload();

}
