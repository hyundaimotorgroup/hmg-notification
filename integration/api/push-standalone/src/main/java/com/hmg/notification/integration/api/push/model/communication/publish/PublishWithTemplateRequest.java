package com.hmg.notification.integration.api.push.model.communication.publish;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Objects;
import org.springframework.validation.annotation.Validated;

@Validated
public record PublishWithTemplateRequest(
    @NotBlank(message = "[Request Body] {to} must be given") String to,
    Map<
        @NotNull(message = "[Request Body] key of {parameters} must be given")
        @NotBlank(message = "[Request Body] key of {parameters} must have content") String,
        String> parameters,
    @Enum(setDefaultValue = true, clazz = SendMode.class, message = "[Request Body] {mode} must be one of (SEND_AND_HISTORY, HISTORY_ONLY)")
    @JsonSetter(nulls = Nulls.SKIP)
    String mode) {
  public PublishWithTemplateRequest(
      final String to,
      final Map<String, String> parameters,
      final String mode) {
    this.to = to;
    this.parameters = parameters;
    this.mode = Objects.isNull(mode) ? SendMode.SEND_AND_HISTORY.name() : mode;
  }
}
