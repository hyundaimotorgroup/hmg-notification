package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record CreateKakaotalkTemplateDto(
    UUID applicationId,
    UUID productId,
    String name,
    String description,
    String templateCode,
    String channelId,
    String content,
    String imageUrl,
    String messageType,
    String emphasizeType,
    Boolean securityFlag,
    String categoryCode
) {

  public static CreateKakaotalkTemplateDto of(
      UUID applicationId,
      UUID productId,
      String name,
      String description,
      String templateCode,
      String channelId,
      String content,
      String imageUrl,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode) {
    return CreateKakaotalkTemplateDto.builder()
        .applicationId(applicationId)
        .productId(productId)
        .name(name)
        .description(description)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .imageUrl(imageUrl)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .build();
  }

  public KakaotalkTemplateEntity toEntity() {
    return KakaotalkTemplateEntity.of(
        applicationId,
        productId,
        name,
        description,
        templateCode,
        channelId,
        content,
        imageUrl,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode,
        TemplateRegistrationStatus.REQUESTED,
        true);
  }
}
