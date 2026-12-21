package com.hmg.notification.integration.api.push.model.dto;

import com.hmg.notification.base.common.dto.push.model.device.UpdateDevice;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateDeviceDto(
    UUID deviceId, String locale, String osVersion, String appVersion)
    implements UpdateDevice {

}
