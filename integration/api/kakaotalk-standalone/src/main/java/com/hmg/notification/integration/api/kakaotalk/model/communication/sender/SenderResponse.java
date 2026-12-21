package com.hmg.notification.integration.api.kakaotalk.model.communication.sender;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record SenderResponse(
    String applicationId,
    String channelId,
    String channelSenderKey,
    String channelCategoryCode,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
