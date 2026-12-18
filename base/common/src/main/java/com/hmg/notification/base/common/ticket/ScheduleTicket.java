package com.hmg.notification.base.common.ticket;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;

public interface ScheduleTicket {

  @JsonIgnore
  String getKey();

  @JsonIgnore
  String getTopic(DlqStepType dlqStepType);
}
