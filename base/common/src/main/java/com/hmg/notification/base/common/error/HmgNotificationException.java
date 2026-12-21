package com.hmg.notification.base.common.error;

import lombok.Getter;
import lombok.NonNull;

@Getter
public abstract class HmgNotificationException extends RuntimeException {

  private final ErrorType errorType;
  private final String description;

  public HmgNotificationException(
      String message, String description, @NonNull ErrorType errorType, Throwable throwable) {
    super(message, throwable);
    this.description = description;
    this.errorType = errorType;
  }

  public HmgNotificationException(String message, String description, @NonNull ErrorType errorType) {
    super(message);
    this.description = description;
    this.errorType = errorType;
  }
}
