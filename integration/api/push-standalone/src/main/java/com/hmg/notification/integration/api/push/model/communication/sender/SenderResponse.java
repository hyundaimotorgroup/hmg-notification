package com.hmg.notification.integration.api.push.model.communication.sender;

import java.time.ZonedDateTime;
import java.util.Set;
import lombok.Builder;

@Builder
public record SenderResponse(
    String applicationId,
    String name,
    String apnsArn,
    String gcmArn,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updateBy
) {

}
