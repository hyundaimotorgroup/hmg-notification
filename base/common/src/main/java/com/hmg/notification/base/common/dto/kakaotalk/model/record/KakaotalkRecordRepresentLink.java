package com.hmg.notification.base.common.dto.kakaotalk.model.record;

import java.util.UUID;

public interface KakaotalkRecordRepresentLink {

  UUID representLinkId();

  String linkMo();

  String linkPc();

  String schemeIos();

  String schemeAndroid();
}
