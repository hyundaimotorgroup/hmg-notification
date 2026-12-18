package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record PipelineRecordEntryPageResponse(
    List<PipelineRecordEntryResponse> entries,
    Boolean hasNext,
    Boolean hasPrevious) implements SliceResponse<PipelineRecordEntryResponse> {

  @Override
  public List<PipelineRecordEntryResponse> items() {
    return entries;
  }

}