package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record SafeSearchTemplateDto(UUID applicationId, UUID templateId, UUID productId) {

  public static SafeSearchTemplateDto of(UUID productId, UUID templateId) {
    return SafeSearchTemplateDto.builder()
        .productId(productId)
        .templateId(templateId)
        .build();
  }

  public static SafeSearchTemplateDto of(UUID applicationId, UUID templateId, UUID productId) {
    return SafeSearchTemplateDto.builder()
        .applicationId(applicationId)
        .templateId(templateId)
        .productId(productId)
        .build();
  }
}
