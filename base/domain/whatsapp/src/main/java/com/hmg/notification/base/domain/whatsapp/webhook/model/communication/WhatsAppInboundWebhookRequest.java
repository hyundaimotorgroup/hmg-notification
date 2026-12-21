package com.hmg.notification.base.domain.whatsapp.webhook.model.communication;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hmg.notification.base.common.ticket.ticket.whatsapp.WhatsAppInboundTicket;
import java.util.UUID;
import lombok.Builder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record WhatsAppInboundWebhookRequest(
    String productId,
    String recordEntryId,
    UUID templateId,
    String senderNumber,
    String recipientNumber,
    Object message,
    String idempotencyKey,
    String trackingKey) {

  public static WhatsAppInboundWebhookRequest toWhatsAppInboundWebhookRequest(final WhatsAppInboundTicket ticket) {
    return WhatsAppInboundWebhookRequest.builder()
        .productId(ticket.productId().toString())
        .recordEntryId(ticket.entryId().toString())
        .templateId(ticket.templateId())
        .senderNumber(ticket.sender())
        .recipientNumber(ticket.receiverNumber())
        .message(ticket.message())
        .idempotencyKey(ticket.idempotencyKey())
        .trackingKey(ticket.trackingKey())
        .build();
  }
}