package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class NhnCloudException extends CspException {

  private NhnCloudException(String message, String description, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, CspType.NHN_CLOUD, description, errorType, throwable);
  }

  private NhnCloudException(String message, String description, @NonNull ErrorType errorType) {
    super(message, CspType.NHN_CLOUD, description, errorType);
  }

  public static NhnCloudException of(
      final String message, @NonNull final ErrorType errorType, final Throwable throwable) {
    if (throwable instanceof NhnCloudException) {
      return (NhnCloudException) throwable;
    }

    return new NhnCloudException(message, errorType.getMessage(), errorType, throwable);
  }

  public static NhnCloudException of(
      final String message, String description, @NonNull final ErrorType errorType, final Throwable throwable) {
    if (throwable instanceof NhnCloudException) {
      return (NhnCloudException) throwable;
    }

    return new NhnCloudException(message, description, errorType, throwable);
  }

  public static NhnCloudException of(final String message, final String description, @NonNull final ErrorType errorType) {
    return new NhnCloudException(message, description, errorType);
  }
}
