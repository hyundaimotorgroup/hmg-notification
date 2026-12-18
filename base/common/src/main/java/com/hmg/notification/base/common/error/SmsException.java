package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class SmsException extends BackendException {

  protected SmsException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected SmsException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static SmsException of(@NonNull ErrorType errorType) {
    return new SmsException(errorType.getMessage(), errorType);
  }

  public static SmsException of(String message, @NonNull ErrorType errorType) {
    return new SmsException(message, errorType);
  }

  public static SmsException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof SmsException) {
      return (SmsException) throwable;
    }

    return new SmsException(message, errorType, throwable);
  }
}
