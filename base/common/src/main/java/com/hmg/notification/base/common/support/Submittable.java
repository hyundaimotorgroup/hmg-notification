package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Submittable {

  ZonedDateTime requestedAt();

  ZonedDateTime submittedAt();

  ZonedDateTime deliveredAt();

  ZonedDateTime failedAt();

  String failedReason();
}
