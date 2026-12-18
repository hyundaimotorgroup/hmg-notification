package com.hmg.notification.backends.sms.model.nhn;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;

public class NhnCloudGetOptOutedNumbersResponse extends
    NhnCloudAbstractResponse<OptOutedNumberPageResponse> {

  @JsonProperty("body")
  private OptOutedNumberPageResponse data;

  @Override
  protected OptOutedNumberPageResponse getBody() {
    return data;
  }

}
