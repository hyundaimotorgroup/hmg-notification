package com.hmg.notification.base.common.dto.push.model.device;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import java.util.UUID;

public interface PushDevice {

  UUID deviceId();

  String token();

  UUID applicationId();

  String locale();

  PlatformType platform();

  PushCredentialType pushCredential();

  String awsEndpointArn();

  String deviceUuid();

  String model();

  String os();

  String osVersion();

  String appVersion();
}
