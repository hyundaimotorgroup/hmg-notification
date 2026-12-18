package com.hmg.notification.base.common.dto.kakaotalk.model;

import java.util.UUID;

public interface KakaotalkTemplateButton {

  UUID templateId();

  Integer ordering();

  String type();

  String name();

  String linkMo();

  String linkPc();

  String schemeIos();

  String schemeAndroid();

  Integer bizFormId();

  String pluginId();
}
