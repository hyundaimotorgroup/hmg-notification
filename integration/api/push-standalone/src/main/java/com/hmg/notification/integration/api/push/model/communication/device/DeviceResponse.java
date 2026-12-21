package com.hmg.notification.integration.api.push.model.communication.device;

import java.time.ZonedDateTime;
import java.util.Set;
import lombok.Builder;

@Builder
public record DeviceResponse(
    String deviceId,
    Set<String> aliases,
    String token,
    String platform,
    String pushCredential,
    String locale,
    String deviceUuid,
    String model,
    String os,
    String osVersion,
    String appVersion,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
