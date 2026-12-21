package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class AwsSnsQuotaExceededException extends AwsException {

  private AwsSnsQuotaExceededException(String message, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  public static AwsSnsQuotaExceededException tpsQuotaExceed(String message, Throwable throwable) {
    return new AwsSnsQuotaExceededException(message, ErrorType.AWS_SNS_TPS_ERROR, throwable);
  }

}
