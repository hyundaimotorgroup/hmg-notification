package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class CommonNotificationException extends BackendException {

  protected CommonNotificationException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected CommonNotificationException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static CommonNotificationException of(@NonNull ErrorType errorType) {
    return new CommonNotificationException(errorType.getMessage(), errorType);
  }

  public static CommonNotificationException of(@NonNull ErrorType errorType, Throwable throwable) {
    if (throwable instanceof CommonNotificationException) {
      return (CommonNotificationException) throwable;
    }
    return new CommonNotificationException(errorType.getMessage(), errorType, throwable);
  }

  public static CommonNotificationException of(String message, @NonNull ErrorType errorType) {
    return new CommonNotificationException(message, errorType);
  }

  public static CommonNotificationException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof CommonNotificationException) {
      return (CommonNotificationException) throwable;
    }

    return new CommonNotificationException(message, errorType, throwable);
  }
}
