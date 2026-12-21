package com.hmg.notification.base.common.error;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public abstract class CspException extends HmgNotificationException {

  private final CspType type;

  protected CspException(
      final String message,
      @Enum(clazz = CspType.class) final CspType cspType,
      @Enum(clazz = ErrorType.class) final ErrorType errorType,
      final Throwable throwable) {
    super(message, errorType.getMessage(), errorType, throwable);
    this.type = cspType;
  }

  protected CspException(
      final String message,
      @Enum(clazz = CspType.class) final CspType cspType,
      final String description,
      @Enum(clazz = ErrorType.class) final ErrorType errorType,
      final Throwable throwable) {
    super(message, description, errorType, throwable);
    this.type = cspType;
  }

  protected CspException(
      final String message, @NotNull final CspType cspType, @NotNull final ErrorType errorType) {
    super(message, errorType.getMessage(), errorType);
    this.type = cspType;
  }

  protected CspException(
      final String message, @NotNull final CspType cspType, final String description, @NotNull final ErrorType errorType) {
    super(message, description, errorType);
    this.type = cspType;
  }
}
