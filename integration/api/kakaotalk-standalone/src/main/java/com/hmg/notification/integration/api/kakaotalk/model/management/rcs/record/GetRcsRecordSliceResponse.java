package com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record GetRcsRecordSliceResponse(
    List<GetRcsRecordMaskedSingleResponse> records,
    boolean hasPrevious,
    boolean hasNext
) implements SliceResponse<GetRcsRecordMaskedSingleResponse> {

  @Override
  public List<GetRcsRecordMaskedSingleResponse> items() {
    return records;
  }

}