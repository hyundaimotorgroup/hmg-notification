package com.hmg.notification.base.common.dto.webhook.enumerate;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AwsSesNotificationType {
  BOUNCE("Bounce"),
  COMPLAINT("Complaint"),
  DELIVERY("Delivery"),
  DELIVERY_DELAY("DeliveryDelay"),
  OPEN("Open"),
  CLICK("Click");

  private final String term;

  public static AwsSesNotificationType convert(final String notificationType) {
    for (var value : AwsSesNotificationType.values()) {
      if (StringUtils.equalsIgnoreCase(notificationType, value.term)) {
        return value;
      }
    }
    throw AwsException.of("No such notification type; " + notificationType,
        ErrorType.AWS_SES_CLIENT_ERROR);
  }
}
