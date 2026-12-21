package com.hmg.notification.base.common.ticket;

import java.time.ZonedDateTime;
import java.util.Map;

public interface TemplateSendRequest {

  Map<String, String> parameters();

  ZonedDateTime requestedAt();
}
