package com.hmg.notification.integration.api.pipeline.model.communication;

import java.util.List;
import lombok.Builder;

@Builder
public record PipelineSpecPageResponse(
    List<PipelineSpecResponse> specs,
    Boolean hasNext,
    Boolean hasPrevious) {

}