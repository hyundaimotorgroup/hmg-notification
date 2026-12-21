package com.hmg.notification.base.domain.pipeline.record.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStep;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineRecordStepDto(
    Integer id,
    UUID pipelineRecordId,
    UUID productId,
    UUID pipelineId,
    Long pipelineStepId,
    UUID notificationRecordId,
    NotificationType notificationType,
    UUID applicationId,
    UUID templateId,
    Long order,
    PipelineRecordStepStatus pipelineStepStatus) implements PipelineStep {

}
