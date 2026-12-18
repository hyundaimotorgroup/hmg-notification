package com.hmg.notification.base.common.api.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

public interface SliceResponse<T> {

  @JsonIgnore
  List<T> items();
}
