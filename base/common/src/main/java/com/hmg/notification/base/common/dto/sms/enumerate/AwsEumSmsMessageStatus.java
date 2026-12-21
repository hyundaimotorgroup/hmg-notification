package com.hmg.notification.base.common.dto.sms.enumerate;

/**
 * <a href="https://docs.aws.amazon.com/sms-voice/latest/userguide/configuration-sets-event-format.html#configuration-sets-event-format-sms-protect-example">
 * Aws End User Messaging SMS message status
 * </a>
 */
public enum AwsEumSmsMessageStatus {
  SUCCESSFUL,
  DELIVERED,
  PENDING,
  INVALID,
  UNREACHABLE,
  UNKNOWN,
  BLOCKED,
  CARRIER_UNREACHABLE,
  SPAM,
  INVALID_MESSAGE,
  CARRIER_BLOCKED,
  TTL_EXPIRED,
  ACCEPTED,
  FAILED,
  SENT,
  UNROUTABLE,
  QUEUED,
  PROTECT_BLOCKED;

  public boolean isSuccessful() {
    return this == SUCCESSFUL || this == DELIVERED;
  }
}
