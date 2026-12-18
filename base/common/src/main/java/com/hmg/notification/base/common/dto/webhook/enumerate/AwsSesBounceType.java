package com.hmg.notification.base.common.dto.webhook.enumerate;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AwsSesBounceType {
  UNDETERMINED("Undetermined"),
  PERMANENT("Permanent"),
  TRANSIENT("Transient");

  private final String term;

  public static AwsSesBounceType convert(final String bounceType) {
    for (var value : AwsSesBounceType.values()) {
      if (StringUtils.equalsIgnoreCase(bounceType, value.term)) {
        return value;
      }
    }
    throw AwsException.of("No such bounce type; " + bounceType,
        ErrorType.AWS_SES_CLIENT_ERROR);
  }
}
