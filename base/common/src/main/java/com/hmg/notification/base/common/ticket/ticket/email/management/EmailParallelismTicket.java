package com.hmg.notification.base.common.ticket.ticket.email.management;

import com.hmg.notification.base.common.ticket.ticket.ParallelismTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record EmailParallelismTicket(Integer poolSize) implements ParallelismTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.EMAIL_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
