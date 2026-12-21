package com.hmg.notification.base.common.ticket.ticket;

import java.util.StringJoiner;

public interface PollingIntervalTicket extends ManagementTicket {

  String targetTopic();

  Long intervalMillis();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add("management")
        .add("listener")
        .add("polling-interval")
        .add(targetTopic())
        .toString();
  }
}