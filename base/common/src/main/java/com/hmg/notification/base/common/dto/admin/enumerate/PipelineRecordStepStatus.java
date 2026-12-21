package com.hmg.notification.base.common.dto.admin.enumerate;

public enum PipelineRecordStepStatus {
  PENDING,
  REQUEST_SUBMITTED,
  REQUEST_FAILED,
  DELIVERED,
  DELIVERY_FAILED;

  public PipelineRecordStepStatus getBeforeStatus() {
    return switch (this) {
      case PENDING -> PENDING;
      case REQUEST_SUBMITTED -> PENDING;
      case REQUEST_FAILED -> PENDING;
      case DELIVERED -> REQUEST_SUBMITTED;
      case DELIVERY_FAILED -> REQUEST_SUBMITTED;
    };
  }
}
