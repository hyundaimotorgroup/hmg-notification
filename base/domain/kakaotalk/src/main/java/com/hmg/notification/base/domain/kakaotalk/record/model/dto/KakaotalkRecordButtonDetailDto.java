package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordButtonResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE, toBuilder = true)
public record KakaotalkRecordButtonDetailDto(
    UUID buttonId,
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
    String target,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements KakaotalkRecordButtonResult {

  public static KakaotalkRecordButtonDetailDto of(
      UUID buttonId,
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
      String target) {
    return KakaotalkRecordButtonDetailDto.builder()
        .buttonId(buttonId)
        .recordId(recordId)
        .ordering(ordering)
        .type(type)
        .name(name)
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .bizFormId(bizFormId)
        .pluginId(pluginId)
        .chatExtra(chatExtra)
        .chatEvent(chatEvent)
        .relayId(relayId)
        .oneClickId(oneClickId)
        .productId(productId)
        .target(target)
        .build();
  }
}
