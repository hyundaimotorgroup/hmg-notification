package com.hmg.notification.backends.admin.model.nhn.kakaotalk;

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
public class NhnCloudSenderProfileResponse extends
    NhnCloudAbstractResponse<SenderProfileResponse> {

  @JsonProperty("sender")
  private SenderProfileResponse data;

  @Override
  protected SenderProfileResponse getBody() {
    return data;
  }
}
