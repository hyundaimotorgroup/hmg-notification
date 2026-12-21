package com.hmg.notification.base.common.ticket.ticket;

import java.util.StringJoiner;

public interface ParallelismTicket extends ManagementTicket {

  Integer poolSize();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add("management")
        .add("forkjoin")
        .add("parallelism")
        .toString();
  }
}