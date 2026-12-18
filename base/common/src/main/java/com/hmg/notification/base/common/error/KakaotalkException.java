package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class KakaotalkException extends BackendException {

  protected KakaotalkException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected KakaotalkException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static KakaotalkException of(String message, @NonNull ErrorType errorType) {
    return new KakaotalkException(message, errorType);
  }

  public static KakaotalkException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    return (throwable instanceof KakaotalkException kakaotalkException)
        ? kakaotalkException
        : new KakaotalkException(message, errorType, throwable);
  }
}
