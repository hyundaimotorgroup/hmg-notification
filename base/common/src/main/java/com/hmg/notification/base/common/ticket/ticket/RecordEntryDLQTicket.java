package com.hmg.notification.base.common.ticket.ticket;

public interface RecordEntryDLQTicket extends RecordEntryTicket {

  Long retryCount();
}
