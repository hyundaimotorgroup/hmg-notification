package com.hmg.notification.integration.api.push.model.communication.template;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Validated
@Builder
public record TemplatePayloadCommunicate(
    @JsonProperty("apns")
    @ByteSize(
        value = 4000,
        message = "[Request Body] {apns} payload must be less than 4000 bytes")
    @NotBlank
    String apnsPayload,
    @JsonProperty("gcm")
    @ByteSize(
        value = 4000,
        message = "[Request Body] {gcm} payload must be less than 4000 bytes")
    @NotBlank
    String gcmPayload,
    @JsonProperty("default")
    @ByteSize(
        value = 4000,
        message = "[Request Body] {default} payload must be less than 4000 bytes")
    @NotBlank
    String defaultPayload) {

}
