package com.hmg.notification.base.domain.pipeline.record.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.common.dto.pipeline.model.record.InsertPipelineRecordStep;
import java.util.UUID;
import lombok.Builder;

@Builder
public record InsertPipelineRecordStepDto(
    Integer id,
    UUID pipelineRecordId,
    UUID productId,
    UUID pipelineId,
    String billingKey,
    Long pipelineStepId,
    UUID notificationRecordId,
    NotificationType notificationType,
    UUID applicationId,
    UUID templateId,
    Long order,
    PipelineRecordStepStatus pipelineStepStatus) implements InsertPipelineRecordStep {

}