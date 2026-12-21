package com.hmg.notification.backends.push.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.dto.push.model.device.RegisterDevice;
import lombok.Builder;

@Builder
public record RegisterDeviceMock(
    String userId,
    String token,
    PlatformType platform,
    PushCredentialType pushCredential,
    String locale,
    String deviceUuid,
    String model,
    String os,
    String osVersion,
    String appVersion)
    implements RegisterDevice {

}
