package com.hmg.notification.backends.sms.model.nhn;

import java.util.Map;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record Recipient(String internationalRecipientNo, Map<String, String> templateParameter) {

  public static Recipient of(@NonNull final String receiverNumber) {
    return Recipient.builder()
        .internationalRecipientNo(receiverNumber)
        .build();
  }
}