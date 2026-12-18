package com.hmg.notification.base.common.dto.email.enumerate;

import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;

public enum EmailScheduledStatusType {
  SCHEDULE_WAITING {
    @Override
    public EmailScheduledStatusType success() {
      return SCHEDULE_PUBLISHING;
    }

    @Override
    public EmailScheduledStatusType failure() {
      return SCHEDULE_FAILED;
    }
  },
  SCHEDULE_PUBLISHING {
    @Override
    public EmailScheduledStatusType success() {
      return SCHEDULE_PUBLISHED;
    }

    @Override
    public EmailScheduledStatusType failure() {
      return SCHEDULE_FAILED;
    }
  },
  SCHEDULE_PUBLISHED,
  SCHEDULE_FAILED,
  SCHEDULE_CANCELED;

  public EmailScheduledStatusType success() {
    throw EmailException.of(
        "Given status could not be succeeded; " + this, ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
  }

  public EmailScheduledStatusType failure() {
    throw EmailException.of(
        "Given status could not be failed; " + this, ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
  }
}
