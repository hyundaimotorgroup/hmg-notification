package com.hmg.notification.backends.admin.model.nhn.sms;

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
public class NhnCloudSenderNumberResponse extends
    NhnCloudAbstractResponse<SenderNumberPageResponse> {

  @JsonProperty("body")
  private SenderNumberPageResponse data;

  @Override
  public SenderNumberPageResponse getBody() {
    return data;
  }
}
