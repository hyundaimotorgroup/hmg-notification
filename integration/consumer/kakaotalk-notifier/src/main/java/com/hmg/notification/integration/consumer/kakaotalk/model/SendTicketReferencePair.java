package com.hmg.notification.integration.consumer.kakaotalk.model;

import com.hmg.notification.base.common.ticket.ticket.SendTicket;
import lombok.With;

public record SendTicketReferencePair<TICKET extends SendTicket, RECORD>(
    TICKET ticket,
    @With RECORD record) {

  public static <TICKET extends SendTicket, RECORD> SendTicketReferencePair<TICKET, RECORD> of(TICKET ticket, RECORD record) {
    return new SendTicketReferencePair<>(ticket, record);
  }
}
