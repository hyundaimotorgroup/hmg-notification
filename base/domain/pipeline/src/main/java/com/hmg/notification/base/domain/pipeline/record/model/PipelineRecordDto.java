package com.hmg.notification.base.domain.pipeline.record.model;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineRecordDto(
    UUID id,
    UUID productId,
    UUID apiKeyId,
    UUID pipelineId,
    String billingKey,
    String receiverNumber,
    Map<String, String> parameters,
    PipelineRecordStatus pipelineRecordStatus
) {

}
