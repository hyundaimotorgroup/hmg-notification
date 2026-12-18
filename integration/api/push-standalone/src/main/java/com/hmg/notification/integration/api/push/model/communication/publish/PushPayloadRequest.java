package com.hmg.notification.integration.api.push.model.communication.publish;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hmg.notification.integration.api.push.model.dto.PushCommonPayloadDto;
import com.hmg.notification.integration.api.push.model.dto.PushPayloadDto;
import com.hmg.notification.base.common.dto.push.model.template.PushPayloadWithCommon;

public record PushPayloadRequest(
    String apns,
    String gcm,
    @JsonProperty("default") String defaultPayload,
    PushCommonPayloadRequest common) {

  public static final PushCommonPayloadDto EMPTY_COMMON_PAYLOAD = PushCommonPayloadDto.builder()
      .build();

  public PushPayloadWithCommon toDto() {
    return PushPayloadDto.builder()
        .apnsPayload(apns)
        .gcmPayload(gcm)
        .defaultPayload(defaultPayload)
        .commonPayload(common == null ? EMPTY_COMMON_PAYLOAD : common.toDto())
        .build();
  }
}
