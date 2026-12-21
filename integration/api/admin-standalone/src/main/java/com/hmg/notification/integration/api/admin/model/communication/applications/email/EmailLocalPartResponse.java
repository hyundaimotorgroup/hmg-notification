package com.hmg.notification.integration.api.admin.model.communication.applications.email;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record EmailLocalPartResponse(
    String localPart,
    String fromName,
    ZonedDateTime createdAt
) {

}
