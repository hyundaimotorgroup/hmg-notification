package com.hmg.notification.base.domain.rcs.template.model.dto;

import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record RcsTemplateDetailDto(
    Long id,
    UUID entryId,
    UUID applicationId,
    UUID productId,
    String name,
    String label,
    String description,
    RcsContent content,
    Boolean enabled,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements RcsTemplateResult {

  public static RcsTemplateDetailDto of(
      Long id,
      UUID entryId,
      UUID productId,
      UUID applicationId,
      String name,
      String label,
      String description,
      RcsContent content,
      Boolean enabled,
      Set<String> sectors,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy) {
    return RcsTemplateDetailDto.builder()
        .id(id)
        .entryId(entryId)
        .productId(productId)
        .applicationId(applicationId)
        .name(name)
        .label(label)
        .description(description)
        .content(content)
        .enabled(enabled)
        .sectors(sectors)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }
}
