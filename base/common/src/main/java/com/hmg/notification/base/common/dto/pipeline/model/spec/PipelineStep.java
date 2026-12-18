package com.hmg.notification.base.common.dto.pipeline.model.spec;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import java.util.UUID;

public interface PipelineStep {

  Long pipelineStepId();

  UUID productId();

  UUID pipelineId();

  NotificationType notificationType();

  UUID applicationId();

  UUID templateId();

  Long order();

}
