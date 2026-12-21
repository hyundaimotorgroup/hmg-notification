package com.hmg.notification.integration.api.admin.model.communication.applications.push;

import jakarta.validation.constraints.NotBlank;
import java.time.ZonedDateTime;

public record UpdatePushApplicationArnRequest(
    @NotBlank(message = "[Request Body] {platformApplicationArn} must be given")
    String platformApplicationArn,
    String directory,
    ZonedDateTime expireDate) {

}
