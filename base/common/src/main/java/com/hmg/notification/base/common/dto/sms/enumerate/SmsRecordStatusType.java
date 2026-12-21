package com.hmg.notification.base.common.dto.sms.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import java.util.Set;

public enum SmsRecordStatusType {
  REQUEST_ACCEPTED,
  REQUEST_SUBMITTING {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return REQUEST_SUBMITTING_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_SUBMITTED {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return REQUEST_SUBMITTED_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_FAILED {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return REQUEST_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERED {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return DELIVERED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERY_FAILED {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return DELIVERY_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DRY_RUN {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return DRY_RUN_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_CANCELED {
    @Override
    public Set<SmsRecordStatusType> previous() {
      return REQUEST_CANCELED_PREVIOUS_CANDIDATES;
    }
  };

  private static final Set<SmsRecordStatusType> REQUEST_SUBMITTING_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED);
  private static final Set<SmsRecordStatusType> REQUEST_CANCELED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED);
  private static final Set<SmsRecordStatusType> REQUEST_SUBMITTED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED);
  private static final Set<SmsRecordStatusType> REQUEST_FAILED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_FAILED, REQUEST_SUBMITTING);
  private static final Set<SmsRecordStatusType> DELIVERED_PREVIOUS_CANDIDATES = Set.of(REQUEST_SUBMITTED, DELIVERED);
  private static final Set<SmsRecordStatusType> DELIVERY_FAILED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED, DELIVERY_FAILED, DELIVERED);
  private static final Set<SmsRecordStatusType> DRY_RUN_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING);

  public Set<SmsRecordStatusType> previous() {
    throw SmsException.of(
        "Given status does not have previous status; " + this, ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
  }
}
