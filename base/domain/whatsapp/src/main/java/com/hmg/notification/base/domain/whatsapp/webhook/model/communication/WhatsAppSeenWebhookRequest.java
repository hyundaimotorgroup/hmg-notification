package com.hmg.notification.base.domain.whatsapp.webhook.model.communication;

import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppSeenWebhookRequest(
    String productId,
    String recordEntryId,
    Long recordId,
    Long recordNumber,
    UUID templateId,
    String senderNumber,
    String recipientNumber,
    ZonedDateTime seenAt,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    String idempotencyKey,
    String trackingKey) {

  public static WhatsAppSeenWebhookRequest toWhatsAppSeenWebhookRequest(final WhatsAppRecordResult record) {
    return WhatsAppSeenWebhookRequest.builder()
        .productId(record.productId().toString())
        .recordEntryId(Objects.toString(record.entryId(), null))
        .recordId(record.recordId())
        .recordNumber(record.globalUniqueId())
        .templateId(record.templateId())
        .senderNumber(record.sender())
        .recipientNumber(record.recipientNumber())
        .seenAt(record.seenAt())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .idempotencyKey(record.idempotencyKey())
        .trackingKey(record.trackingKey())
        .build();
  }
}