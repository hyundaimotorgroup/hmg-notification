package com.hmg.notification.backends.push.model.dto;

import com.hmg.notification.base.common.dto.push.model.device.UpdateDevice;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateDeviceMock(
    UUID deviceId, String userId, String locale, String osVersion, String appVersion)
    implements UpdateDevice {

}
