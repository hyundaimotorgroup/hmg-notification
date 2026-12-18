package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class WhatsAppException extends BackendException {

  protected WhatsAppException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected WhatsAppException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static WhatsAppException of(@NonNull ErrorType errorType) {
    return new WhatsAppException(errorType.getMessage(), errorType);
  }

  public static WhatsAppException of(@NonNull ErrorType errorType, Throwable throwable) {
    if (throwable instanceof WhatsAppException) {
      return (WhatsAppException) throwable;
    }
    return new WhatsAppException(errorType.getMessage(), errorType, throwable);
  }

  public static WhatsAppException of(String message, @NonNull ErrorType errorType) {
    return new WhatsAppException(message, errorType);
  }

  public static WhatsAppException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof WhatsAppException) {
      return (WhatsAppException) throwable;
    }

    return new WhatsAppException(message, errorType, throwable);
  }
}
