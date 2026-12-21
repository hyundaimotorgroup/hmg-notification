package com.hmg.notification.base.common.ticket.ticket.sms.management;

import com.hmg.notification.base.common.ticket.ticket.ParallelismTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record SmsParallelismTicket(Integer poolSize) implements ParallelismTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.SMS_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
