package com.hmg.notification.backends.sms.model.csp;

import java.time.ZonedDateTime;

public interface CspSmsOptOutedNumberResponse {

  String number();

  String timestamp();

}
