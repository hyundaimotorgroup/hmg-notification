package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class RecipientGroupException extends BackendException {

  protected RecipientGroupException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected RecipientGroupException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static RecipientGroupException of(String message, @NonNull ErrorType errorType) {
    return new RecipientGroupException(message, errorType);
  }

  public static RecipientGroupException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof RecipientGroupException) {
      return (RecipientGroupException) throwable;
    }

    return new RecipientGroupException(message, errorType, throwable);
  }
}
