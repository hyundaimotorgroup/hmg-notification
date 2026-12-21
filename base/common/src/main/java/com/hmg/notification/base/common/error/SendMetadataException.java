package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class SendMetadataException extends BackendException {

  protected SendMetadataException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected SendMetadataException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static SendMetadataException of(String message, @NonNull ErrorType errorType) {
    return new SendMetadataException(message, errorType);
  }

  public static SendMetadataException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof SendMetadataException) {
      return (SendMetadataException) throwable;
    }

    return new SendMetadataException(message, errorType, throwable);
  }
}
