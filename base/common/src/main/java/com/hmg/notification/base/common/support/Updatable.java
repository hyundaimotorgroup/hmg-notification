package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Updatable {

  ZonedDateTime updatedAt();

  String updatedBy();
}
