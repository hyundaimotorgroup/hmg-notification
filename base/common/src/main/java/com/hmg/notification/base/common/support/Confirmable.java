package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Confirmable {

  ZonedDateTime confirmedAt();

  String confirmedBy();
}
