package com.hmg.notification.base.common.ticket.ticket;

public interface RecordDLQTicket extends RecordTicket {

  Long retryCount();
}
