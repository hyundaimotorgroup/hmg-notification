package com.hmg.notification.base.domain.pipeline.record.model;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineRecordEntryDto(
    UUID id,
    UUID pipelineId,
    String pipelineName,
    String billingKey,
    String receiverNumber,
    PipelineRecordStatus pipelineRecordStatus,
    List<PipelineRecordStepDto> steps,
    ZonedDateTime createdAt,
    String createdBy) {

}