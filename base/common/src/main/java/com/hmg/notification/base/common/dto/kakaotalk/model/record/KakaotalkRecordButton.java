package com.hmg.notification.base.common.dto.kakaotalk.model.record;

public interface KakaotalkRecordButton {

  Integer recordId();

  Integer ordering();

  String type();

  String name();

  String linkMo();

  String linkPc();

  String schemeIos();

  String schemeAndroid();

  Integer bizFormId();

  String pluginId();

  String chatExtra();

  String chatEvent();

  String relayId();

  String oneClickId();

  String productId();

  String target();
}
