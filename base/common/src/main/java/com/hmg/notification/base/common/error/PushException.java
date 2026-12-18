package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class PushException extends BackendException {

  protected PushException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected PushException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static PushException of(String message, @NonNull ErrorType errorType) {
    return new PushException(message, errorType);
  }

  public static PushException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof PushException) {
      return (PushException) throwable;
    }

    return new PushException(message, errorType, throwable);
  }
}
