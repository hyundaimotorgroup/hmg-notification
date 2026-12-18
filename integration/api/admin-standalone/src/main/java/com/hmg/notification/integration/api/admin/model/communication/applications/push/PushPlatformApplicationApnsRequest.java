package com.hmg.notification.integration.api.admin.model.communication.applications.push;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.BooleanUtils;

public record PushPlatformApplicationApnsRequest(
    @NotBlank(message = "[Request Body] {teamId} must be given") String teamId,
    @NotBlank(message = "[Request Body] {bundleId} must be given") String bundleId,
    @NotBlank(message = "[Request Body] {signingKeyId} must be given") String signingKeyId,
    Boolean sandbox) {

  public PushPlatformApplicationApnsRequest(
      final String teamId,
      final String bundleId,
      final String signingKeyId,
      final Boolean sandbox) {
    this.teamId = teamId;
    this.bundleId = bundleId;
    this.signingKeyId = signingKeyId;
    this.sandbox = BooleanUtils.isTrue(sandbox);
  }

}
