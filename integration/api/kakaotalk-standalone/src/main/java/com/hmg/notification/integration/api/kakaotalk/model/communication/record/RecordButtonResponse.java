package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordButtonResponse(
    Integer ordering,
    String type,
    String name,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    Integer bizFormId,
    String pluginId,
    String chatExtra,
    String chatEvent,
    String relayId,
    String oneClickId,
    String productId,
    String target) {

  public static RecordButtonResponse of(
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
    return RecordButtonResponse.builder()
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
