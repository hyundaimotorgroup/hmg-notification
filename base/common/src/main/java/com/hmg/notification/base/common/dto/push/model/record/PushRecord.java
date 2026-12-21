package com.hmg.notification.base.common.dto.push.model.record;

import java.util.UUID;

public interface PushRecord extends PushRecordHistory {

  UUID productId();

  UUID applicationId();

  UUID templateId();

  Integer payloadId();

  String templateName();

  String deviceUuid();

  String model();

  String os();

  String osVersion();

  String appVersion();

  String methodKey();

  Boolean ableToResend();
}
