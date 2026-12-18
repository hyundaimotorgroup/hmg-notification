package com.hmg.notification.base.common.dto.webhook.enumerate;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AwsSesComplaintFeedbackType {
  ABUSE("abuse"),
  AUTH_FAILURE("auth-failure"),
  FRAUD("fraud"),
  NOT_SPAM("not-spam"),
  OTHER("other"),
  VIRUS("virus");

  private final String term;

  public static AwsSesComplaintFeedbackType convert(final String complaintFeedbackType) {
    for (var value : values()) {
      if (StringUtils.equalsIgnoreCase(complaintFeedbackType, value.term)) {
        return value;
      }
    }
    throw AwsException.of("No such complaint feedback type; " + complaintFeedbackType,
        ErrorType.AWS_SES_CLIENT_ERROR);
  }
}
