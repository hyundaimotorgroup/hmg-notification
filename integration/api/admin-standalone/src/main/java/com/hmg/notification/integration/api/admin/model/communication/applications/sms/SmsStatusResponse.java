package com.hmg.notification.integration.api.admin.model.communication.applications.sms;

import lombok.Builder;

@Builder
public record SmsStatusResponse(
    Boolean use,
    Boolean block,
    String blockReason) {

}
