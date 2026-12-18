package com.hmg.notification.integration.api.kakaotalk.model.communication.template;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record TemplatePageResponse(
    List<TemplateResponse> results, Integer page, Integer size, Long totalItems) {

  public static TemplatePageResponse of(
      List<TemplateResponse> results,
      Integer page,
      Integer size,
      Long totalItems) {
    return TemplatePageResponse.builder()
        .results(results)
        .page(page)
        .size(size)
        .totalItems(totalItems)
        .build();
  }
}
