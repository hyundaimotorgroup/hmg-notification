package com.hmg.notification.base.common.ticket.ticket.email.management;

import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record EmailListenerToggleTicket(
    String targetTopic,
    Action action) implements ListenerToggleTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.EMAIL_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
