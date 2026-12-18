package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class AdminException extends BackendException {

  protected AdminException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected AdminException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  protected AdminException(String message, String description, ErrorType errorType) {
    super(message, description, errorType);
  }

  public static AdminException of(@NonNull ErrorType errorType) {
    return new AdminException(errorType.getMessage(), errorType);
  }


  public static AdminException of(@NonNull ErrorType errorType, @NonNull Throwable throwable) {
    return new AdminException(errorType.getMessage(), errorType, throwable);
  }

  public static AdminException of(String message, @NonNull ErrorType errorType) {
    return new AdminException(message, errorType);
  }

  public static AdminException of(@NonNull ErrorType errorType, String description) {
    return new AdminException(description, description, errorType);
  }

  public static AdminException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof AdminException) {
      return (AdminException) throwable;
    }

    return new AdminException(message, errorType, throwable);
  }
}
