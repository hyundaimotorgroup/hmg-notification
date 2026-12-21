package com.hmg.notification.integration.api.admin.model.communication.applications;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ApiKeyResponse(
    UUID apiKey,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy
) {

}
