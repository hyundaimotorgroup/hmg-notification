package com.hmg.notification.base.domain.sms.setting.webhook.model.communication;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record SmsWebhookRequest(
    String productId,
    String recordId,
    String type,
    String status,
    String senderNumber,
    String recipientNumber,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String resultCode,
    String failedReason) {

}
