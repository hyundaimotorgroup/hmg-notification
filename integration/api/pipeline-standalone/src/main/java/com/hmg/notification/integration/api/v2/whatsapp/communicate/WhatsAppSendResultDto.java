package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendResult;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppTicketDto;

public record WhatsAppSendResultDto(
    Long globalUniqueId,
    String recipientNumber,
    WhatsAppRecordStatusType status
) implements WhatsAppSendResult {

  public static WhatsAppSendResultDto of(final WhatsAppTicketDto ticket) {
    return new WhatsAppSendResultDto(ticket.globalUniqueId(), ticket.recipientNumber(), ticket.status());
  }
}