package com.hmg.notification.base.domain.push.template.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record TemplateSearchOptions(
    UUID applicationId,
    UUID templateId,
    String templateName,
    String locale
) {

}
