package com.hmg.notification.base.common.dto.pipeline.model.spec;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import java.util.UUID;

public interface UpsertPipelineStep {

  UUID productId();

  NotificationType notificationType();

  UUID applicationId();

  UUID templateId();

}
