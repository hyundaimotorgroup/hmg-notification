package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record RecordsSingleSliceResponse(
    List<RecordsSingleResponse> records,
    Boolean hasNext,
    Boolean hasPrevious
) implements SliceResponse<RecordsSingleResponse> {

  @Override
  public List<RecordsSingleResponse> items() {
    return records;
  }


}
