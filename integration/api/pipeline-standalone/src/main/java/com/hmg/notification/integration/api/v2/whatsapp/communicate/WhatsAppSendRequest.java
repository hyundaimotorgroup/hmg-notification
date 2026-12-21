package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.constraints.annotation.PhoneNumber;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSendParameterDto;

public record WhatsAppSendRequest(
    @PhoneNumber(message = "[Request Body] {recipientNumber} must be phone number") String recipientNumber,
    String idempotencyKey,
    String trackingKey,
    WhatsAppSendParameterDto parameter) {

}
