package com.hmg.notification.backends.kakaotalk.model.nhn.send;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record SendButton(
    Integer ordering,
    String type,
    String name,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    String chatExtra,
    String chatEvent,
    Integer bizFormId,
    String pluginId,
    String relayId,
    String oneClickId,
    String productId,
    String target) {

  public static SendButton of(
      Integer ordering,
      String type,
      String name,
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid,
      Integer bizFormId,
      String pluginId
  ) {
    return SendButton.builder()
        .ordering(ordering)
        .type(type)
        .name(name)
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .bizFormId(bizFormId)
        .pluginId(pluginId)
        .build();
  }
}
