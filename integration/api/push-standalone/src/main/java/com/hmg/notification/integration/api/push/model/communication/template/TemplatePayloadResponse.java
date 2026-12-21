package com.hmg.notification.integration.api.push.model.communication.template;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record TemplatePayloadResponse(
    @JsonProperty("apns") String apnsPayload,
    @JsonProperty("gcm") String gcmPayload,
    @JsonProperty("default") String defaultPayload,
    ZonedDateTime createdAt,
    String createdBy) {

}
