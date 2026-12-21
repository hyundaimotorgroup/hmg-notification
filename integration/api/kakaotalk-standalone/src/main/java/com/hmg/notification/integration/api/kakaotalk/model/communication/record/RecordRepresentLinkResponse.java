package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordRepresentLinkResponse(
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid
) {

  public static RecordRepresentLinkResponse of(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid
  ) {
    return RecordRepresentLinkResponse.builder()
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .build();
  }
}
