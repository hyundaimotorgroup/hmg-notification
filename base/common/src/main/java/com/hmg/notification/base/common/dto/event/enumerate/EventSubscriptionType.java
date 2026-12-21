package com.hmg.notification.base.common.dto.event.enumerate;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;

public enum EventSubscriptionType {
  MESSAGE_REQUEST_ACCEPTED,
  MESSAGE_REQUEST_FAILED,
  MESSAGE_REQUEST_SUBMITTED,
  MESSAGE_REQUEST_CANCELED;


  public static EventSubscriptionType getEventSubscriptionType(
      final PushRecordStatusType type
  ) {
    return switch(type) {
      case PushRecordStatusType.REQUEST_ACCEPTED -> MESSAGE_REQUEST_ACCEPTED;
      case PushRecordStatusType.REQUEST_FAILED -> MESSAGE_REQUEST_FAILED;
      case PushRecordStatusType.REQUEST_SUBMITTED -> MESSAGE_REQUEST_SUBMITTED;
      case PushRecordStatusType.REQUEST_CANCELED -> MESSAGE_REQUEST_CANCELED;
      default -> null;
    };
  }
}
