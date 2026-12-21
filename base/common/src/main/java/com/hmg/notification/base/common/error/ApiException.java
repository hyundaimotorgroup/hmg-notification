package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class ApiException extends BackendException {

  protected ApiException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected ApiException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static ApiException of(String message, @NonNull ErrorType errorType) {
    return new ApiException(message, errorType);
  }

  public static ApiException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof ApiException) {
      return (ApiException) throwable;
    }

    return new ApiException(message, errorType, throwable);
  }
}
