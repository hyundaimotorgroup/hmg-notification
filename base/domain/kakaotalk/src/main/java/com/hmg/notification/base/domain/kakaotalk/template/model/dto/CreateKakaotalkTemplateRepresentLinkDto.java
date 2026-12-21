package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateRepresentLinkEntity;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record CreateKakaotalkTemplateRepresentLinkDto(
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid
) {

  public static CreateKakaotalkTemplateRepresentLinkDto of(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid
  ) {
    return CreateKakaotalkTemplateRepresentLinkDto.builder()
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .build();
  }

  public KakaotalkTemplateRepresentLinkEntity toEntity() {
    return KakaotalkTemplateRepresentLinkEntity.of(
        linkMo,
        linkPc,
        schemeIos,
        schemeAndroid
    );
  }
}
