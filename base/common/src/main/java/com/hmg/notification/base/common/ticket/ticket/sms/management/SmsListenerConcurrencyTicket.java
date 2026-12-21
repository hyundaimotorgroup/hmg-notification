package com.hmg.notification.base.common.ticket.ticket.sms.management;

import com.hmg.notification.base.common.ticket.ticket.ListenerConcurrencyTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record SmsListenerConcurrencyTicket(
    String targetTopic,
    Integer concurrency) implements ListenerConcurrencyTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.SMS_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

}
