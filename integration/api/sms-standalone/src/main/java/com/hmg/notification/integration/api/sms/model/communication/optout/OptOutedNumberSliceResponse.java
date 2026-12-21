package com.hmg.notification.integration.api.sms.model.communication.optout;

import com.hmg.notification.base.common.api.response.SliceResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record OptOutedNumberSliceResponse(
    List<OptOutedNumberResponse> numbers,
    Boolean hasNext,
    Boolean hasPrevious
) implements SliceResponse<OptOutedNumberResponse> {

  @Override
  public List<OptOutedNumberResponse> items() {
    return numbers;
  }


}
