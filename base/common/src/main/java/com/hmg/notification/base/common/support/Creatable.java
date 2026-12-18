package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Creatable {

  ZonedDateTime createdAt();

  String createdBy();
}
