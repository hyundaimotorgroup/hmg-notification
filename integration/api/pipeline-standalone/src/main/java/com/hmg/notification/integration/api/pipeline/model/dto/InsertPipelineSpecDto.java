package com.hmg.notification.integration.api.pipeline.model.dto;

import com.hmg.notification.base.common.dto.pipeline.model.spec.InsertPipelineSpec;
import com.hmg.notification.base.common.dto.pipeline.model.spec.UpsertPipelineStep;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record InsertPipelineSpecDto(
    UUID productId,
    String name,
    String description,
    List<? extends UpsertPipelineStep> steps) implements
    InsertPipelineSpec {

}
