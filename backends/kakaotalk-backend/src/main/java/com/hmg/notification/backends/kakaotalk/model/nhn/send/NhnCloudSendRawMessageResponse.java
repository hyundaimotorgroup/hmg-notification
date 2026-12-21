package com.hmg.notification.backends.kakaotalk.model.nhn.send;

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
public class NhnCloudSendRawMessageResponse extends
    NhnCloudAbstractResponse<SendRawMessageResponse> {

  @JsonProperty("message")
  private SendRawMessageResponse data;

  @Override
  protected SendRawMessageResponse getBody() {
    return data;
  }
}
