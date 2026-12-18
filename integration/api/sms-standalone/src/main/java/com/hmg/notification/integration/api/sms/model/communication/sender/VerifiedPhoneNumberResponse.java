package com.hmg.notification.integration.api.sms.model.communication.sender;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record VerifiedPhoneNumberResponse(
    UUID productId,
    String senderNumber,
    String createdBy,
    ZonedDateTime createdAt,
    String updatedBy,
    ZonedDateTime updateAt,
    ZonedDateTime expiredAt
) {

}