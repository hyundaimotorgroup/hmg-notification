package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class NhnCloudSenderProfileListResponse extends
    NhnCloudAbstractResponse<List<SenderProfileResponse>> {

  @JsonProperty("senders")
  private List<SenderProfileResponse> data;

  @Override
  protected List<SenderProfileResponse> getBody() {
    return data;
  }
}
