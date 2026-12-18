package com.hmg.notification.integration.api.push.model.communication.publish;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.validation.annotation.Validated;

@Validated
public record PublishWithoutTemplateRequest(
    @NotBlank(message = "[Request Body] {to} must be given") String to,
    Boolean useGcmSystemFieldsForCommon,
    @Enum(setDefaultValue = true, clazz = SendMode.class, message = "[Request Body] {mode} must be one of (SEND_AND_HISTORY, HISTORY_ONLY)") @JsonSetter(nulls = Nulls.SKIP) String mode,
    @NotNull(message = "[Request Body] {payload} must be given") PushPayloadRequest payload) {

  public PublishWithoutTemplateRequest(
      final String to,
      final Boolean useGcmSystemFieldsForCommon,
      final String mode,
      final PushPayloadRequest payload) {
    this.to = to;
    this.useGcmSystemFieldsForCommon = BooleanUtils.isNotFalse(useGcmSystemFieldsForCommon);
    this.mode = Objects.isNull(mode) ? SendMode.SEND_AND_HISTORY.name() : mode;
    this.payload = payload;
  }
}
