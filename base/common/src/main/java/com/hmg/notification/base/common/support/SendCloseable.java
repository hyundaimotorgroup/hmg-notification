package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface SendCloseable {

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();
}
