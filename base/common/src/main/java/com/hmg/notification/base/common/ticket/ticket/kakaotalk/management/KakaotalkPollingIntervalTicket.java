package com.hmg.notification.base.common.ticket.ticket.kakaotalk.management;

import com.hmg.notification.base.common.ticket.ticket.PollingIntervalTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record KakaotalkPollingIntervalTicket(
    String targetTopic,
    Long intervalMillis) implements PollingIntervalTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.KAKAOTALK_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
