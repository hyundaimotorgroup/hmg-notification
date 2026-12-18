package com.hmg.notification.base.common.ticket.ticket.sms.management;

import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record SmsListenerToggleTicket(
    String targetTopic,
    Action action) implements ListenerToggleTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.SMS_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }


}
