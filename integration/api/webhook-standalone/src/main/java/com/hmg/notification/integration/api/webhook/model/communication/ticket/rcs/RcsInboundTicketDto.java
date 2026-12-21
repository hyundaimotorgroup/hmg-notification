package com.hmg.notification.integration.api.webhook.model.communication.ticket.rcs;

import com.hmg.notification.base.common.ticket.ticket.rcs.RcsInboundTicket;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsInboundTicketDto(
    UUID productId,
    UUID entryId,
    UUID templateId,
    String sender,
    String receiverNumber,
    Object message,
    String idempotencyKey,
    String trackingKey
) implements RcsInboundTicket {

}
