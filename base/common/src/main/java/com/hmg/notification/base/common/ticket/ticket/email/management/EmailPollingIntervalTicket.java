package com.hmg.notification.base.common.ticket.ticket.email.management;

import com.hmg.notification.base.common.ticket.ticket.PollingIntervalTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record EmailPollingIntervalTicket(
    String targetTopic,
    Long intervalMillis) implements PollingIntervalTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.EMAIL_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
