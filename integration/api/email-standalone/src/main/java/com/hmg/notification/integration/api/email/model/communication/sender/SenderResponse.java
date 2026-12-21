package com.hmg.notification.integration.api.email.model.communication.sender;

import java.time.ZonedDateTime;
import java.util.Set;
import lombok.Builder;

@Builder
public record SenderResponse(
    String applicationId,
    String email,
    String name,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
