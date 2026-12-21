package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordRepresentLinkResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record KakaotalkRecordRepresentLinkDetailDto(
    UUID representLinkId,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements KakaotalkRecordRepresentLinkResult {

  public static KakaotalkRecordRepresentLinkDetailDto of(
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
    return KakaotalkRecordRepresentLinkDetailDto.builder()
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
