package com.hmg.notification.base.common.support;

import java.time.ZonedDateTime;

public interface Deletable {

  ZonedDateTime deletedAt();

  String deletedBy();
}
