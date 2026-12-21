package com.hmg.notification.integration.api.webhook.model.communication.aws.sns;

import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum AwsSnsMessageType {
  SUBSCRIPTION_CONFIRMATION("SubscriptionConfirmation"),
  NOTIFICATION("Notification"),
  UNSUBSCRIBE_CONFIRMATION("UnsubscribeConfirmation"),
  UNKNOWN("Unknown");

  private final String value;

  private final static Map<String, AwsSnsMessageType> CONSTANTS = new HashMap<>();

  static {
    for (AwsSnsMessageType c : AwsSnsMessageType.values()) {
      CONSTANTS.put(c.value, c);
    }
  }

  public static AwsSnsMessageType from(String value) {
    var messageType = CONSTANTS.get(value);
    return messageType == null ? UNKNOWN : messageType;
  }
}
