package com.hmg.notification.integration.api.push.model.communication.device;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public record CreateMappingRequest(
    @Uuid(message = "[Request Body] {deviceId} must be UUID")
    @NotNull(message = "[Request Body] {deviceId} must be given") String deviceId,
    @NotNull(message = "[Request Body] {alias} must be given")
    @NotBlank(message = "[Request Body] {alias} must be given")
    @Length(max = 255, message = "[Request Body] length of {alias} must be smaller than 255")
    String alias) {

}
