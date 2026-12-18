package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class SectorException extends BackendException {

  protected SectorException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected SectorException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static SectorException of(String message, @NonNull ErrorType errorType) {
    return new SectorException(message, errorType);
  }

  public static SectorException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof SectorException) {
      return (SectorException) throwable;
    }

    return new SectorException(message, errorType, throwable);
  }
}
