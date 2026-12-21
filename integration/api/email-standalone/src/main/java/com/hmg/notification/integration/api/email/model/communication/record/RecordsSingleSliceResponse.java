package com.hmg.notification.integration.api.email.model.communication.record;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record RecordsSingleSliceResponse(
    List<RecordSingleResponse> records,
    Boolean hasNext,
    Boolean hasPrevious
) implements SliceResponse<RecordSingleResponse> {

  @Override
  public List<RecordSingleResponse> items() {
    return records;
  }

}
