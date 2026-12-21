package com.hmg.notification.integration.api.sms.model.communication.sender;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record SenderResponse(String applicationId, String senderNumber,
                             ZonedDateTime createdAt, String createdBy, ZonedDateTime updatedAt,
                             String updatedBy) {

}
