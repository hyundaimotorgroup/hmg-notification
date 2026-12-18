package com.hmg.notification.base.common.ticket.ticket;

import java.util.StringJoiner;

public interface ListenerToggleTicket extends ManagementTicket {

  String targetTopic();

  Action action();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add("management")
        .add("listener")
        .add("toggle")
        .add(targetTopic())
        .toString();
  }

  enum Action {
    START, STOP, PAUSE, RESUME
  }
}