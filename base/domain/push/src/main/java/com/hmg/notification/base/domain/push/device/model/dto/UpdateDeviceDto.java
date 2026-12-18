package com.hmg.notification.base.domain.push.device.model.dto;

import lombok.Builder;

@Builder
public record UpdateDeviceDto(String locale, String osVersion, String appVersion) {

}
