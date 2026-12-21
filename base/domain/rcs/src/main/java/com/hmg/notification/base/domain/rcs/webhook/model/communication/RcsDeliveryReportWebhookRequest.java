package com.hmg.notification.base.domain.rcs.webhook.model.communication;

import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import java.time.ZonedDateTime;
import java.util.Objects;
import lombok.Builder;

@Builder
public record RcsDeliveryReportWebhookRequest(
    String productId,
    String recordEntryId,
    Long recordId,
    Long recordNumber,
    String templateId,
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

  public static RcsDeliveryReportWebhookRequest toRcsDeliveryReportWebhookRequest(final RcsRecordResult record) {
    return RcsDeliveryReportWebhookRequest.builder()
        .productId(Objects.toString(record.productId(), null))
        .recordEntryId(Objects.toString(record.entryId(), null))
        .recordId(record.recordId())
        .recordNumber(record.globalUniqueId())
        .templateId(Objects.toString(record.templateId(), null))
        .status(Objects.toString(record.status(), null))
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
