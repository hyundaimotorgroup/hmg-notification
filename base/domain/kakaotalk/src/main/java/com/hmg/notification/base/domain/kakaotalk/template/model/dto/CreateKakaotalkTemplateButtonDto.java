package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateButtonEntity;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record CreateKakaotalkTemplateButtonDto(
    UUID templateId,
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

  public static CreateKakaotalkTemplateButtonDto of(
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
    return CreateKakaotalkTemplateButtonDto.builder()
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

  public KakaotalkTemplateButtonEntity toEntity() {
    return KakaotalkTemplateButtonEntity.of(
        templateId,
        ordering,
        type,
        name,
        linkMo,
        linkPc,
        schemeIos,
        schemeAndroid,
        bizFormId,
        pluginId
    );
  }
}
