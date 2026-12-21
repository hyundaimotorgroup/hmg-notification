package com.hmg.notification.base.common.dto.push.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;

public enum PushScheduledStatusType {
  SCHEDULE_WAITING {
    @Override
    public PushScheduledStatusType success() {
      return SCHEDULE_PUBLISHING;
    }

    @Override
    public PushScheduledStatusType failure() {
      return SCHEDULE_FAILED;
    }
  },
  SCHEDULE_PUBLISHING {
    @Override
    public PushScheduledStatusType success() {
      return SCHEDULE_PUBLISHED;
    }

    @Override
    public PushScheduledStatusType failure() {
      return SCHEDULE_FAILED;
    }
  },
  SCHEDULE_PUBLISHED,
  SCHEDULE_FAILED,
  SCHEDULE_CANCELED;

  public PushScheduledStatusType success() {
    throw PushException.of(
        "Given status could not be succeeded; " + this, ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
  }

  public PushScheduledStatusType failure() {
    throw PushException.of(
        "Given status could not be failed; " + this, ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
  }
}
