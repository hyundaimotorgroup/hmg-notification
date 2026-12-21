package com.hmg.notification.integration.batch.billing.model.communicate;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class NhnCloudGetKakaotalkHistoryResponse extends
    NhnCloudAbstractResponse<GetHistoryResponse> {

  @JsonProperty("message")
  private Data body;

  @Override
  public GetHistoryResponse getBody() {
    // NOTE: null check will be added when API response body scheme changed
    return body.data;
  }

  @Getter
  @ToString
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Data{
    @JsonProperty("data")
    private GetHistoryResponse data;
  }

}
