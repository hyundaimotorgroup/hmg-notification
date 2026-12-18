package com.hmg.notification.base.common.dto.kakaotalk.model;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.List;

public interface KakaotalkTemplateResult extends KakaotalkTemplate, Creatable, Updatable {

  List<? extends KakaotalkTemplateButtonResult> buttons();

  KakaotalkTemplateRepresentLinkResult representLink();

  KakaotalkTemplateResult withRenderedAttributes(String content,
      List<? extends KakaotalkTemplateButtonResult> buttons);
}
