package com.hmg.notification.base.common.ticket.ticket.kakaotalk.management;

import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record KakaotalkListenerToggleTicket(
    String targetTopic,
    Action action) implements ListenerToggleTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.KAKAOTALK_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
