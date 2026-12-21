package com.hmg.notification.base.domain.whatsapp.webhook.model.communication;

import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppDeliveryReportWebhookRequest(
    String productId,
    String recordEntryId,
    Long recordId,
    Long recordNumber,
    UUID templateId,
    String status,
    String senderNumber,
    String recipientNumber,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,
    String idempotencyKey,
    String trackingKey) {

  public static WhatsAppDeliveryReportWebhookRequest toDeliveryReportWebhookRequest(final WhatsAppRecordResult record) {
    return WhatsAppDeliveryReportWebhookRequest.builder()
        .productId(record.productId().toString())
        .recordEntryId(Objects.toString(record.entryId()))
        .recordId(record.recordId())
        .recordNumber(record.globalUniqueId())
        .templateId(record.templateId())
        .status(record.status().toString())
        .senderNumber(record.sender())
        .recipientNumber(record.recipientNumber())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .failedReason(record.failedReason())
        .idempotencyKey(record.idempotencyKey())
        .trackingKey(record.trackingKey())
        .build();
  }

}