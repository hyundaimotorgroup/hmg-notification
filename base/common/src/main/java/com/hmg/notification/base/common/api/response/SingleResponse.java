package com.hmg.notification.base.common.api.response;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface SingleResponse<T> {

  @JsonIgnore
  T item();
}
