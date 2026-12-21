package com.hmg.notification.integration.api.push.model.communication.publish;

import com.hmg.notification.integration.api.push.model.dto.PushCommonPayloadDto;

public record PushCommonPayloadRequest(
    String title,
    String body,
    String appLink,
    String badge,
    String sound) {

  public PushCommonPayloadDto toDto() {
    return new PushCommonPayloadDto(title, body, appLink, badge, sound);
  }
}
