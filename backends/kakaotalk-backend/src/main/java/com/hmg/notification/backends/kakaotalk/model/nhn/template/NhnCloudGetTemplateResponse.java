package com.hmg.notification.backends.kakaotalk.model.nhn.template;

import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class NhnCloudGetTemplateResponse extends NhnCloudAbstractResponse<NhnTemplateDetail> {

  private NhnTemplateDetail template;

  @Override
  protected NhnTemplateDetail getBody() {
    return template;
  }
}
