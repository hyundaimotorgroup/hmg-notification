package com.hmg.notification.modules.csp.nhn.model;

import lombok.ToString;

@ToString
public class NhnCloudHeaderOnlyResponse extends NhnCloudAbstractResponse<Void> {

  @Override
  protected Void getBody() {
    return null;
  }
}
