package com.hmg.notification.base.domain.pipeline.record.model;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineRecordDetailDto(
    UUID id,
    UUID productId,
    UUID apiKeyId,
    UUID pipelineId,
    String pipelineName,
    String billingKey,
    String receiverNumber,
    PipelineRecordStatus pipelineRecordStatus,
    Map<String, String> parameters,
    List<PipelineRecordStepDto> pipelineRecordStepList,
    ZonedDateTime createdAt,
    String createdBy) {

}
