package com.hmg.notification.integration.api.admin.model.communication.applications.sms;

import lombok.Builder;

@Builder
public record SmsApplicationAwsCandidateResponse(
    String senderNumber,
    String arn,
    String payer) {

}
