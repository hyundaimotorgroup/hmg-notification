package com.hmg.notification.base.common.ticket.ticket.push.management;

import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record PushListenerToggleTicket(
    String targetTopic,
    Action action
) implements ListenerToggleTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.PUSH_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
