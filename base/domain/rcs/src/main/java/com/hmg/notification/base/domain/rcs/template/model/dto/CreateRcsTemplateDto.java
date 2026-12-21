package com.hmg.notification.base.domain.rcs.template.model.dto;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import lombok.AccessLevel;
import lombok.Builder;
import org.apache.commons.lang3.EnumUtils;

@Builder(access = AccessLevel.PROTECTED)
public record CreateRcsTemplateDto(
    String name,
    String label,
    String description,
    RcsContent content,
    RcsContentType contentType
) {

  public static CreateRcsTemplateDto of(
      String name,
      String label,
      String description,
      RcsContent content) {
    return CreateRcsTemplateDto.builder()
        .name(name)
        .label(label)
        .description(description)
        .content(content)
        .contentType(content != null ? EnumUtils.getEnumIgnoreCase(RcsContentType.class, content.type()) : null)
        .build();
  }
}
