package com.hmg.notification.base.domain.push.device.model.dto;

import lombok.Builder;

@Builder
public record SafeSearchPushTagDto(Integer applicationId, String tag) {

}
