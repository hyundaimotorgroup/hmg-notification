package com.hmg.notification.base.domain.rcs.template.model.dto;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import java.util.Set;
import lombok.Builder;

@Builder
public record SearchRcsTemplateDto(
    String name,
    String label,
    RcsContentType contentType,
    Set<String> sectors,
    Integer page,
    Integer size
) {

}