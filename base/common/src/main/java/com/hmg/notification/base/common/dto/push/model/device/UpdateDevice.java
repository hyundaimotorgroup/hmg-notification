package com.hmg.notification.base.common.dto.push.model.device;

import java.util.UUID;

public interface UpdateDevice {

  UUID deviceId();

  String locale();

  String osVersion();

  String appVersion();
}
