package com.hmg.notification.base.domain.email.webhook.model.communication;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record EmailWebhookRequest(
    String productId,
    String recordId,
    String senderEmail,
    String senderName,
    String receiverEmail,
    String receiverName,
    String status,
    String resultCode,
    String primaryFailureType,
    String secondaryFailureType,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason) {

}
