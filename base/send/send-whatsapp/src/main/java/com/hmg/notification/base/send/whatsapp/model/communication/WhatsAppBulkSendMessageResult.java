package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppTicketDto;
import java.util.List;
import java.util.UUID;

public record WhatsAppBulkSendMessageResult(
    UUID entryId,
    UUID templateId,
    List<WhatsAppTicketDto> tickets) {

}