package com.hmg.notification.base.common.dto.whatsapp.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;

public enum WhatsAppScheduledStatusType {
  REQUEST_SCHEDULED {
    @Override
    public WhatsAppScheduledStatusType success() {
      return REQUEST_PUBLISHING;
    }

    @Override
    public WhatsAppScheduledStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_PUBLISHING {
    @Override
    public WhatsAppScheduledStatusType success() {
      return REQUEST_PUBLISHED;
    }

    @Override
    public WhatsAppScheduledStatusType failure() {
      return REQUEST_FAILED;
    }
  },
  REQUEST_PUBLISHED,
  REQUEST_FAILED;

  public WhatsAppScheduledStatusType success() {
    throw WhatsAppException.of(
        "Given status could not be succeeded; " + this, ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
  }

  public WhatsAppScheduledStatusType failure() {
    throw WhatsAppException.of(
        "Given status could not be failed; " + this, ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
  }
}
