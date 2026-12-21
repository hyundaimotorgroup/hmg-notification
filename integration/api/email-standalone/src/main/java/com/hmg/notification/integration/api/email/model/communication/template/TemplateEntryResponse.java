package com.hmg.notification.integration.api.email.model.communication.template;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record TemplateEntryResponse(
    String templateId,
    String name,
    String description,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
