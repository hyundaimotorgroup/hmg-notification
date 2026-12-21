package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import lombok.Builder;

@Builder
public record PipelineSendResponse(
    String recordId,
    PipelineRecordStatus status) {

}
