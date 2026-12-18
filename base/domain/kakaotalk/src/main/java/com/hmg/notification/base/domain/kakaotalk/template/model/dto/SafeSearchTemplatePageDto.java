package com.hmg.notification.base.domain.kakaotalk.template.model.dto;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder(access = AccessLevel.PACKAGE)
public record SafeSearchTemplatePageDto(UUID productId, PageRequest pageRequest) {

  public static SafeSearchTemplatePageDto of(UUID productId, PageRequest pageRequest) {
    return SafeSearchTemplatePageDto.builder()
        .productId(productId)
        .pageRequest(pageRequest)
        .build();
  }
}
