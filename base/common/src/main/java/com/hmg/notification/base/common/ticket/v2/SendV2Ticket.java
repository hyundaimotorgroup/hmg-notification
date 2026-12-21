package com.hmg.notification.base.common.ticket.v2;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface SendV2Ticket {

  Long retryCount();

  @JsonIgnore
  String getKey();

  @JsonIgnore
  String getTopic();

}
