package com.hmg.notification.base.domain.rcs.webhook.model.communication;

import com.hmg.notification.base.common.ticket.ticket.rcs.RcsInboundTicket;
import java.util.Objects;
import lombok.Builder;

@Builder
public record RcsInboundWebhookRequest(
    String productId,
    String recordEntryId,
    String templateId,
    String senderNumber,
    String recipientNumber,
    Object message,
    String idempotencyKey,
    String trackingKey
) {

  public static RcsInboundWebhookRequest toRcsInboundWebhookRequest(final RcsInboundTicket ticket) {
    return RcsInboundWebhookRequest.builder()
        .productId(Objects.toString(ticket.productId(), null))
        .recordEntryId(Objects.toString(ticket.entryId(), null))
        .templateId(Objects.toString(ticket.templateId(), null))
        .senderNumber(ticket.sender())
        .recipientNumber(ticket.receiverNumber())
        .message(ticket.message())
        .idempotencyKey(ticket.idempotencyKey())
        .trackingKey(ticket.trackingKey())
        .build();
  }


}
