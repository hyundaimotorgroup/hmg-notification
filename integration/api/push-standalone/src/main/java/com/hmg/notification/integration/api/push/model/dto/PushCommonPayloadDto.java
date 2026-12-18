package com.hmg.notification.integration.api.push.model.dto;

import com.hmg.notification.base.common.dto.push.model.template.PushCommonPayload;
import lombok.Builder;

@Builder
public record PushCommonPayloadDto(
    String title,
    String body,
    String appLink,
    String badge,
    String sound) implements PushCommonPayload {

}
