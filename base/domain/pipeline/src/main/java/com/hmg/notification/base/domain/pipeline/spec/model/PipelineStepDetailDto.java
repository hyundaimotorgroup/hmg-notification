package com.hmg.notification.base.domain.pipeline.spec.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStepResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineStepDetailDto(
    Long pipelineStepId,
    UUID productId,
    UUID pipelineId,
    NotificationType notificationType,
    UUID applicationId,
    UUID templateId,
    Long order,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements PipelineStepResult {

}
