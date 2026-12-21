package com.hmg.notification.integration.api.webhook.model.communication.ticket.whatsapp;

import com.hmg.notification.base.common.ticket.ticket.whatsapp.WhatsAppInboundTicket;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppInboundTicketDto(
    UUID productId,
    UUID entryId,
    UUID templateId,
    String sender,
    String receiverNumber,
    Object message,
    String idempotencyKey,
    String trackingKey) implements WhatsAppInboundTicket {

}