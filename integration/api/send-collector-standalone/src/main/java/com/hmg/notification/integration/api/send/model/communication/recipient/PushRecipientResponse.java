package com.hmg.notification.integration.api.send.model.communication.recipient;

import com.hmg.notification.base.domain.send.excel.PushReceiver;
import java.util.Map;

public record PushRecipientResponse(
    String deviceId,
    Map<String, String> parameters,
    Integer rowNumber
) implements RecipientResponse {

  public static PushRecipientResponse from(PushReceiver pushReceiver, Integer rowNumber) {
    return new PushRecipientResponse(pushReceiver.deviceId(), pushReceiver.parameters(), rowNumber);
  }
}
