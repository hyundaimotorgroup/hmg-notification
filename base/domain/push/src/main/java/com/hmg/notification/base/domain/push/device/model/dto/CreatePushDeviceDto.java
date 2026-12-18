package com.hmg.notification.base.domain.push.device.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@With
@Builder
public record CreatePushDeviceDto(
    String token,
    UUID applicationId,
    PlatformType platform,
    PushCredentialType pushCredential,
    String locale,
    String deviceUuid,
    String awsEndpointArn,
    String model,
    String os,
    String osVersion,
    String appVersion,
    List<String> tags) {

}
