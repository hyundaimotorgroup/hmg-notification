package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineRecordSearchOptions(
    ZonedDateTime from,
    ZonedDateTime to,
    PipelineRecordStatus status,
    UUID recordId,
    UUID pipelineId,
    String pipelineName,
    String phoneNumber,
    String billingKey,
    int page,
    int size) {

}