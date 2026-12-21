package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateRepresentLinkResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record KakaotalkTemplateRepresentLinkDetailDto(
    UUID representLinkId,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements KakaotalkTemplateRepresentLinkResult {

  public static KakaotalkTemplateRepresentLinkDetailDto of(
      UUID representLinkId,
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy
  ) {
    return KakaotalkTemplateRepresentLinkDetailDto.builder()
        .representLinkId(representLinkId)
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }
}
