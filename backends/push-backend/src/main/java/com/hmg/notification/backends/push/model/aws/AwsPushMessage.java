package com.hmg.notification.backends.push.model.aws;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record AwsPushMessage(
    @JsonProperty("default") String defaultPayload,
    @JsonProperty("GCM") String gcmPayload,
    @JsonProperty("APNS") String apnsPayload,
    @JsonProperty("APNS_SANDBOX") String apnsSandboxPayload) {

}
