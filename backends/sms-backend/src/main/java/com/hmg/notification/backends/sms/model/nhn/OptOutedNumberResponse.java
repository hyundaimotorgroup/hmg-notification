package com.hmg.notification.backends.sms.model.nhn;

import com.hmg.notification.backends.sms.model.csp.CspSmsOptOutedNumberResponse;
import com.hmg.notification.backends.sms.model.dto.SmsOptOutedNumberDetailDto;
import java.time.ZonedDateTime;

public record OptOutedNumberResponse(
    String unsubscribeNo,
    String recipientNo,
    String requestDate
) implements CspSmsOptOutedNumberResponse {

  public String number() {
    return recipientNo;
  }

  public String timestamp() {
    return requestDate;
  }

  public static SmsOptOutedNumberDetailDto toDetailDto(final CspSmsOptOutedNumberResponse response) {
    return SmsOptOutedNumberDetailDto.builder()
        .number(response.number())
        .createdAt(response.timestamp())
        .build();
  }

}
