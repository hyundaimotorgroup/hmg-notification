package com.hmg.notification.base.common.ticket.ticket.push.management;

import com.hmg.notification.base.common.ticket.ticket.PollingIntervalTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record PushPollingIntervalTicket(
    String targetTopic,
    Long intervalMillis) implements PollingIntervalTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.PUSH_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
