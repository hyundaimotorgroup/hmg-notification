package com.hmg.notification.backends.pipeline.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineSendResultTicket(
    NotificationType notificationType,
    UUID pipelineRecordId,
    UUID recordId,
    String status
) {

}
