package com.hmg.notification.base.common.dto.kakaotalk.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;

public enum KakaotalkRecordStatusType {
  REQUEST_ACCEPTED {
    @Override
    public KakaotalkRecordStatusType success() {
      return REQUEST_SUBMITTED;
    }

    @Override
    public KakaotalkRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_SUBMITTING {
    @Override
    public KakaotalkRecordStatusType success() {
      return REQUEST_SUBMITTED;
    }

    @Override
    public KakaotalkRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_SUBMITTED {
    @Override
    public KakaotalkRecordStatusType success() {
      return DELIVERED;
    }

    @Override
    public KakaotalkRecordStatusType failure() {
      return DELIVERY_FAILED;
    }
  },
  REQUEST_FAILED {
    @Override
    public KakaotalkRecordStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  DELIVERED {
    @Override
    public KakaotalkRecordStatusType success() {
      return this;
    }
  },
  DELIVERY_FAILED {
    @Override
    public KakaotalkRecordStatusType failure() {
      return this;
    }
  };

  public KakaotalkRecordStatusType success() {
    throw KakaotalkException.of(
        "Given status could not be succeeded; " + this,
        ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
  }

  public KakaotalkRecordStatusType failure() {
    throw KakaotalkException.of(
        "Given status could not be failed; " + this,
        ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR);
  }
}
