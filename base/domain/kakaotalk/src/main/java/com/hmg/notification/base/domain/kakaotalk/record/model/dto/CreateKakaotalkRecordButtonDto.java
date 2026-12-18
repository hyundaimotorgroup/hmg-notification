package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateButtonResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordButton;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordButtonEntity;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record CreateKakaotalkRecordButtonDto(
    Integer recordId,
    Integer ordering,
    String type,
    String name,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    Integer bizFormId,
    String pluginId,
    String chatExtra,
    String chatEvent,
    String relayId,
    String oneClickId,
    String productId,
    String target
) {

  public static CreateKakaotalkRecordButtonDto from(
      KakaotalkTemplateButtonResult button,
      String chatExtra,
      String chatEvent,
      String relayId,
      String oneClickId,
      String productId,
      String target) {
    return CreateKakaotalkRecordButtonDto.builder()
        .ordering(button.ordering())
        .type(button.type())
        .name(button.name())
        .linkMo(button.linkMo())
        .linkPc(button.linkPc())
        .schemeIos(button.schemeIos())
        .schemeAndroid(button.schemeAndroid())
        .bizFormId(button.bizFormId())
        .pluginId(button.pluginId())
        .chatExtra(chatExtra)
        .chatEvent(chatEvent)
        .relayId(relayId)
        .oneClickId(oneClickId)
        .productId(productId)
        .target(target)
        .build();
  }

  public static CreateKakaotalkRecordButtonDto from(
      KakaotalkRecordButton button) {
    return CreateKakaotalkRecordButtonDto.builder()
        .ordering(button.ordering())
        .type(button.type())
        .name(button.name())
        .linkMo(button.linkMo())
        .linkPc(button.linkPc())
        .schemeIos(button.schemeIos())
        .schemeAndroid(button.schemeAndroid())
        .bizFormId(button.bizFormId())
        .pluginId(button.pluginId())
        .chatExtra(button.chatExtra())
        .chatEvent(button.chatEvent())
        .relayId(button.relayId())
        .oneClickId(button.oneClickId())
        .productId(button.productId())
        .target(button.target())
        .build();
  }

  public KakaotalkRecordButtonEntity toEntity() {
    return KakaotalkRecordButtonEntity.of(
        recordId,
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
