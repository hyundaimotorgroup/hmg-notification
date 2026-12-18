package com.hmg.notification.integration.api.admin.model.communication.template.rcs;

import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsTemplateDetailResponse(
    UUID templateId,
    UUID productId,
    String name,
    String label,
    String description,
    RcsContent content,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}

