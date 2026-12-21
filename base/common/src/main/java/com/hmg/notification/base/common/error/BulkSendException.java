package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class BulkSendException extends BackendException {

  protected BulkSendException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected BulkSendException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static BulkSendException of(String message, @NonNull ErrorType errorType) {
    return new BulkSendException(message, errorType);
  }

  public static BulkSendException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof BulkSendException) {
      return (BulkSendException) throwable;
    }

    return new BulkSendException(message, errorType, throwable);
  }
}
