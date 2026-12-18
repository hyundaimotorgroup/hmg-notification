package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.dto.pipeline.model.spec.PipelineSpecResult;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;
import org.apache.commons.lang3.stream.Streams;

@Builder
public record PipelineSpecResponse(
    String pipelineId,
    String name,
    String description,
    Long size,
    List<PipelineStepCommunication> steps,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

  public static PipelineSpecResponse of(final PipelineSpecResult result) {
    return PipelineSpecResponse.builder()
        .pipelineId(result.pipelineId().toString())
        .name(result.name())
        .description(result.description())
        .size(result.size())
        .steps(Streams.of(result.steps())
            .map(PipelineStepCommunication::of)
            .toList())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }
}
