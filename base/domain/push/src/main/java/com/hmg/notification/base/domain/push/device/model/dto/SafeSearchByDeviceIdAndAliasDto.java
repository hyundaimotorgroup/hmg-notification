package com.hmg.notification.base.domain.push.device.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByDeviceIdAndAliasDto(UUID applicationId, UUID deviceId, String alias) {

}
