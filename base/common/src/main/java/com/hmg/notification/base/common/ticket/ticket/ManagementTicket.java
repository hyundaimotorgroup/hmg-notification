package com.hmg.notification.base.common.ticket.ticket;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface ManagementTicket {

  @JsonIgnore
  String getKey();

  @JsonIgnore
  String getTopic();
}
