package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateRepresentLinkResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordRepresentLink;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordRepresentLinkEntity;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record CreateKakaotalkRecordRepresentLinkDto(
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid
) {

  public static CreateKakaotalkRecordRepresentLinkDto from(KakaotalkTemplateRepresentLinkResult representLink) {
    return CreateKakaotalkRecordRepresentLinkDto.builder()
        .linkMo(representLink.linkMo())
        .linkPc(representLink.linkPc())
        .schemeIos(representLink.schemeIos())
        .schemeAndroid(representLink.schemeAndroid())
        .build();
  }

  public static CreateKakaotalkRecordRepresentLinkDto from(
      KakaotalkRecordRepresentLink representLink) {
    return CreateKakaotalkRecordRepresentLinkDto.builder()
        .linkMo(representLink.linkMo())
        .linkPc(representLink.linkPc())
        .schemeIos(representLink.schemeIos())
        .schemeAndroid(representLink.schemeAndroid())
        .build();
  }

  public KakaotalkRecordRepresentLinkEntity toEntity() {
    return KakaotalkRecordRepresentLinkEntity.of(
        linkMo,
        linkPc,
        schemeIos,
        schemeAndroid
    );
  }
}
