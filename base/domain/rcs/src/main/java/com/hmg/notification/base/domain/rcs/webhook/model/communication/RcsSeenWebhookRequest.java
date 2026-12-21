package com.hmg.notification.base.domain.rcs.webhook.model.communication;

import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import java.time.ZonedDateTime;
import java.util.Objects;
import lombok.Builder;

@Builder
public record RcsSeenWebhookRequest(
    String productId,
    String recordEntryId,
    Long recordId,
    Long recordNumber,
    String templateId,
    String status,
    String senderNumber,
    String recipientNumber,
    ZonedDateTime seenAt,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    String idempotencyKey,
    String trackingKey) {

  public static RcsSeenWebhookRequest toRcsSeenWebhookRequest(final RcsRecordResult record) {
    return RcsSeenWebhookRequest.builder()
        .productId(Objects.toString(record.productId(), null))
        .recordEntryId(Objects.toString(record.entryId(), null))
        .recordId(record.recordId())
        .recordNumber(record.globalUniqueId())
        .templateId(Objects.toString(record.templateId(), null))
        .status(Objects.toString(record.status(), null))
        .recipientNumber(record.recipientNumber())
        .senderNumber(record.sender())
        .seenAt(record.seenAt())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .idempotencyKey(record.idempotencyKey())
        .trackingKey(record.trackingKey())
        .build();
  }
}
