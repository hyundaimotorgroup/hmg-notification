package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class EmailException extends BackendException {

  protected EmailException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected EmailException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static EmailException of(@NonNull final ErrorType errorType) {
    return new EmailException(errorType.getMessage(), errorType);
  }

  public static EmailException of(@NonNull ErrorType errorType, Throwable e) {
    return new EmailException(errorType.getMessage(), errorType, e);
  }

  public static EmailException of(String message, @NonNull ErrorType errorType) {
    return new EmailException(message, errorType);
  }

  public static EmailException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof EmailException) {
      return (EmailException) throwable;
    }

    return new EmailException(message, errorType, throwable);
  }
}
