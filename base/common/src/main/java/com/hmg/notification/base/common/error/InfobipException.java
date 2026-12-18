package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class InfobipException extends CspException {

  private InfobipException(String message, String description, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, CspType.INFOBIP, description, errorType, throwable);
  }

  private InfobipException(String message, String description, @NonNull ErrorType errorType) {
    super(message, CspType.INFOBIP, description, errorType);
  }

  public static InfobipException of(
      final String message, @NonNull final ErrorType errorType, final Throwable throwable) {
    if (throwable instanceof InfobipException) {
      return (InfobipException) throwable;
    }

    return new InfobipException(message, errorType.getMessage(), errorType, throwable);
  }

  public static InfobipException of(
      final String message, String description, @NonNull final ErrorType errorType, final Throwable throwable) {
    if (throwable instanceof InfobipException) {
      return (InfobipException) throwable;
    }

    return new InfobipException(message, description, errorType, throwable);
  }

  public static InfobipException of(final String message, final String description, @NonNull final ErrorType errorType) {
    return new InfobipException(message, description, errorType);
  }

  public static InfobipException of(final String message, @NonNull final ErrorType errorType) {
    return new InfobipException(message, message, errorType);
  }
}
