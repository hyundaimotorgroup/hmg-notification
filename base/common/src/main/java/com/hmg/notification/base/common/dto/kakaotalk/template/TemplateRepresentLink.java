package com.hmg.notification.base.common.dto.kakaotalk.template;

import com.hmg.notification.base.common.utils.ObjectUtils;

public record TemplateRepresentLink(
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid
) {

  public static TemplateRepresentLink nullIfEmpty(TemplateRepresentLink templateRepresentLink) {
    if (ObjectUtils.isAllFieldsNull(templateRepresentLink)) {
      return null;
    }

    return templateRepresentLink;
  }
}
