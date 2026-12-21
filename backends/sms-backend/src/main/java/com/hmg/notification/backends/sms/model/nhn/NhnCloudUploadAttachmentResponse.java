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
public class NhnCloudUploadAttachmentResponse extends NhnCloudAbstractResponse<UploadAttachmentResponse> {

  @JsonProperty("body")
  private UploadAttachmentResponse data;

  @Override
  protected UploadAttachmentResponse getBody() {
    return data;
  }
}
