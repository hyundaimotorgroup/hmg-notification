package com.hmg.notification.backends.sms.model.nhn;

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
public class NhnCloudSendResponse extends NhnCloudAbstractResponse<SendResponse> {

  @JsonProperty("body")
  private SendResponse data;

  @Override
  protected SendResponse getBody() {
    return data;
  }
}
