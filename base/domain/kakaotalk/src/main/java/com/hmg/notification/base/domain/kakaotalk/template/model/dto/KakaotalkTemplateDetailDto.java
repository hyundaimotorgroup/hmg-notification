package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplate;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateButtonResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.kakaotalk.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE, toBuilder = true)
public record KakaotalkTemplateDetailDto(
    UUID templateId,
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
    String categoryCode,
    List<KakaotalkTemplateButtonDetailDto> buttons,
    KakaotalkTemplateRepresentLinkDetailDto representLink,
    TemplateRegistrationStatus registrationStatus,
    Boolean enabled,
    Set<String> sectors,
    List<TemplateComment> comments,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements KakaotalkTemplateResult {

  public static KakaotalkTemplateDetailDto detailed(
      UUID templateId,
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
      String categoryCode,
      List<KakaotalkTemplateButtonDetailDto> buttons,
      KakaotalkTemplateRepresentLinkDetailDto representLink,
      TemplateRegistrationStatus registrationStatus,
      Set<String> sectors,
      Boolean enabled,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy
  ) {
    return KakaotalkTemplateDetailDto.builder()
        .templateId(templateId)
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
        .buttons(buttons)
        .representLink(representLink)
        .registrationStatus(registrationStatus)
        .enabled(enabled)
        .sectors(sectors)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }

  public static KakaotalkTemplateDetailDto simple(
      UUID templateId,
      UUID applicationId,
      UUID productId,
      String name,
      String templateCode,
      String channelId,
      TemplateRegistrationStatus registrationStatus,
      ZonedDateTime createdAt,
      ZonedDateTime updatedAt) {
    return KakaotalkTemplateDetailDto.builder()
        .templateId(templateId)
        .applicationId(applicationId)
        .productId(productId)
        .name(name)
        .templateCode(templateCode)
        .channelId(channelId)
        .registrationStatus(registrationStatus)
        .createdAt(createdAt)
        .updatedAt(updatedAt)
        .build();
  }

  @Override
  public KakaotalkTemplateResult withRenderedAttributes(String content,
      List<? extends KakaotalkTemplateButtonResult> buttons) {
    var buttonResult = Stream.ofNullable(buttons)
        .flatMap(Collection::stream)
        .map(item -> (KakaotalkTemplateButtonDetailDto) item)
        .toList();
    return this.toBuilder()
        .content(content)
        .buttons(buttonResult)
        .build();
  }

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.KAKAOTALK)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(templateId)
        .build();
  }

  public KakaotalkTemplate withContent(String content) {
    return this.toBuilder()
        .content(content)
        .build();
  }
}
