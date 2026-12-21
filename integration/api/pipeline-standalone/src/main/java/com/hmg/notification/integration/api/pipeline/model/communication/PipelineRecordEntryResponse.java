package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record PipelineRecordEntryResponse(
    String recordId,
    String pipelineId,
    String pipelineName,
    String billingKey,
    PipelineRecordEntryReceiver receiver,
    PipelineRecordStatus status,
    List<PipelineRecordResponse.PipelineStepRecordCommunication> steps,
    ZonedDateTime createdAt,
    String createdBy) {

}