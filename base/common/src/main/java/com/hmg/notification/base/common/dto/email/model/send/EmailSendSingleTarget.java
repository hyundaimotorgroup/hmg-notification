package com.hmg.notification.base.common.dto.email.model.send;

import java.util.Map;

public interface EmailSendSingleTarget {
  String email();
  String name();
  String localPart();
  Map<String, String> parameters();
}
