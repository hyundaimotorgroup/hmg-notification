package com.hmg.notification.base.common.dto.push.model.device;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;

public interface RegisterDevice {

  String token();

  PlatformType platform();

  PushCredentialType pushCredential();

  String locale();

  String deviceUuid();

  String model();

  String os();

  String osVersion();

  String appVersion();
}
