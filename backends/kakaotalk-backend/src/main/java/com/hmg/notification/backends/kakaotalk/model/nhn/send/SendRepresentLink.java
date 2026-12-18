package com.hmg.notification.backends.kakaotalk.model.nhn.send;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record SendRepresentLink(
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid) {

  public static SendRepresentLink of(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid) {
    return SendRepresentLink.builder()
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .build();
  }
}
