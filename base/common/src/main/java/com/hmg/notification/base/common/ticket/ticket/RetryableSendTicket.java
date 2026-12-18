package com.hmg.notification.base.common.ticket.ticket;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;

public interface RetryableSendTicket {

  @JsonIgnore
  String getKey();

  @JsonIgnore
  String getTopic(DlqStepType dlqStepType);

  Long retryCount();
}
