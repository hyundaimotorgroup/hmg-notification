package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateButtonResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE, toBuilder = true)
public record KakaotalkTemplateButtonDetailDto(
    UUID buttonId,
    UUID templateId,
    Integer ordering,
    String type,
    String name,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    Integer bizFormId,
    String pluginId,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements KakaotalkTemplateButtonResult {

  public static KakaotalkTemplateButtonDetailDto of(
      UUID buttonId,
      UUID templateId,
      Integer ordering,
      String type,
      String name,
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid,
      Integer bizFormId,
      String pluginId,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy
  ) {
    return KakaotalkTemplateButtonDetailDto.builder()
        .buttonId(buttonId)
        .templateId(templateId)
        .ordering(ordering)
        .type(type)
        .name(name)
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .bizFormId(bizFormId)
        .pluginId(pluginId)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }

  public KakaotalkTemplateButtonDetailDto withRenderedText(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid) {
    return this.toBuilder()
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .build();
  }
}
