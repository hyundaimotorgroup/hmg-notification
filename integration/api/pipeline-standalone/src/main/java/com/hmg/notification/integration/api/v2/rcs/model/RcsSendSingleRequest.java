package com.hmg.notification.integration.api.v2.rcs.model;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.hibernate.validator.constraints.Length;

public record RcsSendSingleRequest(
    @NotNull(message = "[Request Body] {recipientNumber} must be given")
    String recipientNumber,
    Map<String, String> parameters,
    @Length(max = 255, message = "[Request Body] length of {trackingKey} must be smaller than 255")
    String trackingKey,
    @Length(max = 255, message = "[Request Body] length of {idempotencyKey} must be smaller than 255")
    String idempotencyKey
) {

}
