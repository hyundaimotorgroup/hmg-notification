package com.hmg.notification.integration.api.pipeline.model.dto;

import com.hmg.notification.integration.api.pipeline.model.communication.PipelineStepCommunication;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.pipeline.model.spec.UpsertPipelineStep;
import java.util.UUID;
import lombok.Builder;
import org.apache.commons.lang3.EnumUtils;

@Builder
public record UpsertPipelineStepDto(
    UUID productId,
    NotificationType notificationType,
    UUID applicationId,
    UUID templateId) implements UpsertPipelineStep {

  public static UpsertPipelineStepDto of(
      final UUID productId,
      final PipelineStepCommunication step) {
    return UpsertPipelineStepDto.builder()
        .productId(productId)
        .notificationType(EnumUtils.getEnumIgnoreCase(
            NotificationType.class,
            step.notificationType()))
        .applicationId(UUID.fromString(step.applicationId()))
        .templateId(UUID.fromString(step.templateId()))
        .build();
  }

}
