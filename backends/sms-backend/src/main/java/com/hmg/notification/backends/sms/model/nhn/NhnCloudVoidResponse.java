package com.hmg.notification.backends.sms.model.nhn;

import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;

public class NhnCloudVoidResponse extends NhnCloudAbstractResponse<Void> {

  @Override
  protected Void getBody() {
    return null;
  }
}
