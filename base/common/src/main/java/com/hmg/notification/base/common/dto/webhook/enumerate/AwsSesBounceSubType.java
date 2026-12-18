package com.hmg.notification.base.common.dto.webhook.enumerate;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AwsSesBounceSubType {
  UNDETERMINED("Determined"),
  GENERAL("General"),
  NO_EMAIL("NoEmail"),
  SUPPRESSED("Suppressed"),
  ON_ACCOUNT_SUPPRESSION_LIST("OnAccountSuppressionList"),
  MAILBOX_FULL("MailboxFull"),
  MESSAGE_TOO_LARGE("MessageTooLarge"),
  CONTENT_REJECTED("ContentRejected"),
  ATTACHMENT_REJECTED("AttachmentRejected");

  private final String term;

  public static AwsSesBounceSubType convert(final String bounceSubType) {
    for (var value : AwsSesBounceSubType.values()) {
      if (StringUtils.equalsIgnoreCase(bounceSubType, value.term)) {
        return value;
      }
    }
    throw AwsException.of("No such bounce type; " + bounceSubType,
        ErrorType.AWS_SES_CLIENT_ERROR);
  }
}
