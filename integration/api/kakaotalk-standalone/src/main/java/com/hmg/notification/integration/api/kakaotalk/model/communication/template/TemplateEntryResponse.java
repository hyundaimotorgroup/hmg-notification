package com.hmg.notification.integration.api.kakaotalk.model.communication.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record TemplateEntryResponse(
    String templateId,
    String name,
    String description,
    String templateCode,
    String channelId,
    String content,
    String messageType,
    String emphasizeType,
    Boolean securityFlag,
    String categoryCode,
    TemplateRegistrationStatus registrationStatus,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

  public static TemplateEntryResponse of(
      String templateId,
      String name,
      String description,
      String templateCode,
      String channelId,
      String content,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode,
      TemplateRegistrationStatus registrationStatus,
      Boolean enabled,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy) {
    return TemplateEntryResponse.builder()
        .templateId(templateId)
        .name(name)
        .description(description)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .registrationStatus(registrationStatus)
        .enabled(enabled)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }
}
