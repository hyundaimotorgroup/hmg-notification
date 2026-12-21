package com.hmg.notification.integration.api.push.model.communication.template;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Set;
import lombok.Builder;

@Builder
public record TemplateWithPayloadResponse(
    String templateId,
    String name,
    String description,
    String defaultLocale,
    Boolean isBasicMode,
    Map<String, TemplatePayloadResponse> localizedPayloads,
    Set<String> tags,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
