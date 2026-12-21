package com.hmg.notification.base.common.dto.email.enumerate;

import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.Set;

public enum EmailRecordStatusType {
  REQUEST_ACCEPTED,
  REQUEST_SUBMITTING {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return REQUEST_SUBMITTING_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_SUBMITTED {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return REQUEST_SUBMITTED_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_FAILED {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return REQUEST_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERED {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return DELIVERED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERY_FAILED {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return DELIVERY_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DRY_RUN {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return DRY_RUN_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_CANCELED {
    @Override
    public Set<EmailRecordStatusType> previous() {
      return REQUEST_CANCELED_CANDIDATES;
    }
  }
  ;

  private static final Set<EmailRecordStatusType> REQUEST_SUBMITTING_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED);
  private static final Set<EmailRecordStatusType> REQUEST_SUBMITTED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED);
  private static final Set<EmailRecordStatusType> REQUEST_FAILED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_FAILED);
  private static final Set<EmailRecordStatusType> DELIVERED_PREVIOUS_CANDIDATES = Set.of(REQUEST_SUBMITTED, DELIVERED);
  private static final Set<EmailRecordStatusType> DELIVERY_FAILED_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED, DELIVERY_FAILED, DELIVERED);
  private static final Set<EmailRecordStatusType> DRY_RUN_PREVIOUS_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING);
  private static final Set<EmailRecordStatusType> REQUEST_CANCELED_CANDIDATES = Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING);

  public Set<EmailRecordStatusType> previous() {
    throw EmailException.of("Given status does not have previous status; " + this,
        ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR);
  }
}
