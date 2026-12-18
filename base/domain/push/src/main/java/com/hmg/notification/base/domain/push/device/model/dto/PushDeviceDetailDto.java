package com.hmg.notification.base.domain.push.device.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushDeviceDetailDto(
    UUID deviceId,
    String token,
    UUID applicationId,
    PlatformType platform,
    PushCredentialType pushCredential,
    String locale,
    String awsEndpointArn,
    String deviceUuid,
    String model,
    String os,
    String osVersion,
    String appVersion,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements PushDeviceResult {

}
