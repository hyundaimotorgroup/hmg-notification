package com.hmg.notification.integration.api.push.model.communication.template;

import java.time.ZonedDateTime;
import java.util.Set;
import lombok.Builder;

@Builder
public record TemplateEntryResponse(
    String applicationId,
    String templateId,
    String name,
    String description,
    String defaultLocale,
    Boolean isBasicMode,
    Set<String> tags,
    Set<String> locales,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
