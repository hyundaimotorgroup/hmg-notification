package com.hmg.notification.base.common.ticket.ticket.kakaotalk.management;

import com.hmg.notification.base.common.ticket.ticket.ParallelismTicket;
import com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic;

public record KakaotalkParallelismTicket(Integer poolSize) implements ParallelismTicket {

  private static final ManagementTicketTopic TOPIC = ManagementTicketTopic.KAKAOTALK_MANAGEMENT;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
