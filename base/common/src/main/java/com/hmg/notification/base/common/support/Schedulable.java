package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Schedulable {

  ZonedDateTime scheduledAt();

  ZonedDateTime canceledAt();

}
