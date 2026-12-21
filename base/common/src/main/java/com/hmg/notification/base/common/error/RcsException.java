package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class RcsException extends BackendException {

  protected RcsException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected RcsException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static RcsException of(@NonNull ErrorType errorType) {
    return new RcsException(errorType.getMessage(), errorType);
  }

  public static RcsException of(@NonNull ErrorType errorType, Throwable throwable) {
    if (throwable instanceof RcsException) {
      return (RcsException) throwable;
    }
    return new RcsException(errorType.getMessage(), errorType, throwable);
  }

  public static RcsException of(String message, @NonNull ErrorType errorType) {
    return new RcsException(message, errorType);
  }

  public static RcsException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof RcsException) {
      return (RcsException) throwable;
    }

    return new RcsException(message, errorType, throwable);
  }
}
