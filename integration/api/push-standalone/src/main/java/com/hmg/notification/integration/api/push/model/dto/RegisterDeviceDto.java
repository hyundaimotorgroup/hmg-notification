package com.hmg.notification.integration.api.push.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.dto.push.model.device.RegisterDevice;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterDeviceDto(
    UUID deviceId,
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
