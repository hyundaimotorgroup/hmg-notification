package com.hmg.notification.base.common.error;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public abstract class BackendException extends HmgNotificationException {

  protected BackendException(
      final String message,
      @Enum(clazz = ErrorType.class) final ErrorType errorType,
      final Throwable throwable) {
    super(message, errorType.getMessage(), errorType, throwable);
  }

  protected BackendException(final String message, @NotNull final ErrorType errorType) {
    super(message, errorType.getMessage(), errorType);
  }

  protected BackendException(final String message, final String description, @NotNull final ErrorType errorType) {
    super(message, description, errorType);
  }
}
