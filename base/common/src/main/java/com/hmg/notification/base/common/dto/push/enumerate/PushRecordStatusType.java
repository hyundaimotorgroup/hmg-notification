package com.hmg.notification.base.common.dto.push.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;

public enum PushRecordStatusType {
  REQUEST_ACCEPTED {
    @Override
    public PushRecordStatusType success() {
      return REQUEST_SUBMITTED;
    }

    @Override
    public PushRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_SUBMITTING {
    @Override
    public PushRecordStatusType success() {
      return REQUEST_SUBMITTED;
    }

    @Override
    public PushRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_FAILED {
    @Override
    public PushRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_SUBMITTED {
    @Override
    public PushRecordStatusType success() {
      return DELIVERED;
    }

    @Override
    public PushRecordStatusType failure() {
      return DELIVERY_FAILED;
    }
  },
  DELIVERED {
    @Override
    public PushRecordStatusType success() {
      return DELIVERED;
    }
  },
  DELIVERY_FAILED {
    @Override
    public PushRecordStatusType failure() {
      return DELIVERY_FAILED;
    }
  },
  REQUEST_CANCELED,
  READ, CLICKED;

  public PushRecordStatusType success() {
    throw PushException.of(
        "Given status could not be succeeded; " + this,
        ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
  }

  public PushRecordStatusType failure() {
    throw PushException.of(
        "Given status could not be failed; " + this, ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR);
  }

  ;
}
