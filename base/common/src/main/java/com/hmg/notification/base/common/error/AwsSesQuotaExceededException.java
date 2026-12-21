package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class AwsSesQuotaExceededException extends AwsException {

  private AwsSesQuotaExceededException(String message, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  public static AwsSesQuotaExceededException dailyQuotaExceeded(String message, Throwable throwable) {
    return new AwsSesQuotaExceededException(message, ErrorType.AWS_SES_DAILY_MESSAGE_EXCEEDED_ERROR, throwable);
  }

  public static AwsSesQuotaExceededException sendingRateExceeded(String message, Throwable throwable) {
    return new AwsSesQuotaExceededException(message, ErrorType.AWS_SES_SENDING_RATE_EXCEEDED_ERROR, throwable);
  }
}
