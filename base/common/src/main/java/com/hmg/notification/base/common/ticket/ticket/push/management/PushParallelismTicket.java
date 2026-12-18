package com.hmg.notification.base.common.ticket.ticket.push.management;

import com.hmg.notification.base.common.ticket.ticket.ParallelismTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record PushParallelismTicket(
    Integer poolSize
) implements ParallelismTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.PUSH_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
