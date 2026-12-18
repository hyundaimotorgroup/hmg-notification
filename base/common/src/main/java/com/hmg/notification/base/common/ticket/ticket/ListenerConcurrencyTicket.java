package com.hmg.notification.base.common.ticket.ticket;

import java.util.StringJoiner;

public interface ListenerConcurrencyTicket extends ManagementTicket {

  String targetTopic();

  Integer concurrency();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add("management")
        .add("listener")
        .add("concurrency")
        .add(targetTopic())
        .toString();
  }
}
