package com.hmg.notification.base.common.ticket.ticket.sms.management;

import com.hmg.notification.base.common.ticket.ticket.PollingIntervalTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record SmsPollingIntervalTicket(
    String targetTopic,
    Long intervalMillis) implements PollingIntervalTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.SMS_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
