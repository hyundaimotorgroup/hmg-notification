package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStepResult;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
public record PipelineStepCommunication(
    @Enum(message = "[Request Body] {notificationType} must be one of { EMAIL, SMS, KAKAOTALK, PUSH }", clazz = NotificationType.class) @NotBlank(message = "[Request Body] {notificationType} must be given") String notificationType,
    @Uuid(message = "[Request Body] {applicationId} must be UUID") @NotBlank(message = "[Request Body] {applicationId} must be given") String applicationId,
    @Uuid(message = "[Request Body] {templateId} must be UUID") @NotBlank(message = "[Request Body] {templateId} must be given") String templateId) {

  public static PipelineStepCommunication of(final PipelineStepResult result) {
    return PipelineStepCommunication.builder()
        .notificationType(result.notificationType().toString())
        .applicationId(result.applicationId().toString())
        .templateId(result.templateId().toString())
        .build();
  }

}
