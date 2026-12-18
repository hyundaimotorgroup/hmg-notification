package com.hmg.notification.integration.api.kakaotalk.model.communication.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record TemplateResponse(
    String templateId,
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
    TemplateRegistrationStatus registrationStatus,
    Boolean enabled,
    List<TemplateComment> comments,
    List<TemplateButtonResponse> buttons,
    TemplateRepresentLinkResponse representLink,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

  public static TemplateResponse of(
      String templateId,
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
      List<TemplateButtonResponse> buttons,
      TemplateRepresentLinkResponse representLink,
      TemplateRegistrationStatus registrationStatus,
      Boolean enabled,
      List<TemplateComment> comments,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy) {
    return TemplateResponse.builder()
        .templateId(templateId)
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
        .comments(comments)
        .buttons(buttons)
        .representLink(representLink)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }

  @Builder(access = AccessLevel.PACKAGE)
  public record TemplateButtonResponse(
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

    public static TemplateButtonResponse of(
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
      return TemplateButtonResponse.builder()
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
  }

  @Builder(access = AccessLevel.PACKAGE)
  public record TemplateRepresentLinkResponse(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid
  ) {

    public static TemplateRepresentLinkResponse of(
        String linkMo,
        String linkPc,
        String schemeIos,
        String schemeAndroid
    ) {
      return TemplateRepresentLinkResponse.builder()
          .linkMo(linkMo)
          .linkPc(linkPc)
          .schemeIos(schemeIos)
          .schemeAndroid(schemeAndroid)
          .build();
    }
  }
}
