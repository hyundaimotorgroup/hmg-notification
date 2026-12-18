package com.hmg.notification.base.common.dto.kakaotalk.model;

import java.util.UUID;

public interface KakaotalkTemplateRepresentLink {

  UUID representLinkId();

  String linkMo();

  String linkPc();

  String schemeIos();

  String schemeAndroid();
}
