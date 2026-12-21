package com.hmg.notification.base.common.dto.rcs.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import java.util.Set;

public enum RcsRecordStatusType {
  REQUEST_ACCEPTED,
  REQUEST_SUBMITTING {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return REQUEST_SUBMITTING_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_SUBMITTED {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return REQUEST_SUBMITTED_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_FAILED {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return REQUEST_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERED {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return DELIVERED_PREVIOUS_CANDIDATES;
    }
  },
  DELIVERY_FAILED {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return DELIVERY_FAILED_PREVIOUS_CANDIDATES;
    }
  },
  DRY_RUN {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return DRY_RUN_PREVIOUS_CANDIDATES;
    }
  },
  REQUEST_CANCELED {
    @Override
    public Set<RcsRecordStatusType> previous() {
      return REQUEST_CANCELED_PREVIOUS_CANDIDATES;
    }
  };

  private static final Set<RcsRecordStatusType> REQUEST_SUBMITTING_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING);
  private static final Set<RcsRecordStatusType> REQUEST_CANCELED_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED);
  private static final Set<RcsRecordStatusType> REQUEST_SUBMITTED_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED);
  private static final Set<RcsRecordStatusType> REQUEST_FAILED_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED, REQUEST_FAILED, REQUEST_SUBMITTING);
  private static final Set<RcsRecordStatusType> DELIVERED_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_SUBMITTED, DELIVERED);
  private static final Set<RcsRecordStatusType> DELIVERY_FAILED_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING, REQUEST_SUBMITTED, DELIVERY_FAILED, DELIVERED);
  private static final Set<RcsRecordStatusType> DRY_RUN_PREVIOUS_CANDIDATES =
      Set.of(REQUEST_ACCEPTED, REQUEST_SUBMITTING);

  public Set<RcsRecordStatusType> previous() {
    throw RcsException.of(
        "Given status does not have previous status; " + this,
        ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR);
  }
}
