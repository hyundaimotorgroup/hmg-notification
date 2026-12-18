package com.hmg.notification.base.domain.pipeline.spec.model;

import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineSpecResult;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStepResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineSpecDetailDto(
    UUID pipelineId,
    UUID productId,
    String name,
    String description,
    Long size,
    Boolean enabled,
    List<? extends PipelineStepResult> steps,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements PipelineSpecResult {

}
