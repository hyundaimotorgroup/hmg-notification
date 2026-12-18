package com.hmg.notification.backends.sms.model.nhn;

import java.util.List;
import lombok.Builder;

@Builder
public record AddOptOutedNumberRequest(
    String unsubscribeNo,
    List<String> recipientNoList) {

  public static AddOptOutedNumberRequest of(final String optOutNumber, final String optOutedNumber) {
    return AddOptOutedNumberRequest.builder()
        .unsubscribeNo(optOutNumber)
        .recipientNoList(List.of(optOutedNumber))
        .build();
  }

}
