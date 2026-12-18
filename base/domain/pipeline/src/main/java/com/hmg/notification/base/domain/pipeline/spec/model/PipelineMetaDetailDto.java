package com.hmg.notification.base.domain.pipeline.spec.model;

import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineMetaResult;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineSpecResult;
import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineStepResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineMetaDetailDto(
    UUID pipelineId,
    UUID productId,
    String name,
    String description,
    Long size,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements PipelineMetaResult {

  public PipelineSpecResult toSpec(List<? extends PipelineStepResult> steps) {
    return PipelineSpecDetailDto.builder()
        .pipelineId(pipelineId)
        .productId(productId)
        .name(name)
        .description(description)
        .enabled(enabled)
        .size(size)
        .steps(steps)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }
}
