package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class AwsException extends CspException {

  protected AwsException(String message, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, CspType.AWS, errorType, throwable);
  }

  protected AwsException(String message, @NonNull ErrorType errorType) {
    super(message, CspType.AWS, errorType);
  }

  public static AwsException of(@NonNull ErrorType errorType) {
    return new AwsException(errorType.getMessage(), errorType);
  }

  public static AwsException of(String message, @NonNull ErrorType errorType) {
    return new AwsException(message, errorType);
  }

  public static AwsException of(@NonNull ErrorType errorType, Throwable throwable) {
    return new AwsException(errorType.getMessage(), errorType, throwable);
  }

  public static AwsException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof AwsException) {
      return (AwsException) throwable;
    }

    return new AwsException(message, errorType, throwable);
  }
}
