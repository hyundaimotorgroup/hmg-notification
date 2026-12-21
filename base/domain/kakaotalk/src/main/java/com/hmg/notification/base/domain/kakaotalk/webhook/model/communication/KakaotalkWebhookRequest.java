package com.hmg.notification.base.domain.kakaotalk.webhook.model.communication;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkWebhookRequest(
    String productId,
    String recordId,
    UUID templateId,
    String templateCode,
    String status,
    String channelId,
    String receiverNumber,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String resultCode,
    String failedReason) {

}
