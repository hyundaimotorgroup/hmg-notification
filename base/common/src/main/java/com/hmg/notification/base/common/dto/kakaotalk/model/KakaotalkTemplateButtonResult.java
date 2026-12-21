package com.hmg.notification.base.common.dto.kakaotalk.model;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;

public interface KakaotalkTemplateButtonResult extends KakaotalkTemplateButton, Creatable,
    Updatable {

  KakaotalkTemplateButtonResult withRenderedText(
      String linkMo, String linkPc, String schemeIos, String schemeAndroid);

}
