package com.hmg.notification.base.common.dto.pipeline.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import java.util.UUID;

public interface InsertPipelineRecordStep {

  Integer id();

  UUID pipelineRecordId();

  UUID productId();

  UUID pipelineId();

  Long pipelineStepId();

  UUID notificationRecordId();

  NotificationType notificationType();

  UUID applicationId();

  UUID templateId();

  Long order();

  PipelineRecordStepStatus pipelineStepStatus();

}
