package com.hmg.notification.base.common.error;

import lombok.NonNull;

public class SendTicketException extends BackendException {

  protected SendTicketException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected SendTicketException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static SendTicketException of(String message, @NonNull ErrorType errorType) {
    return new SendTicketException(message, errorType);
  }

  public static SendTicketException of(
      String message, @NonNull ErrorType errorType, @NonNull Throwable throwable) {
    if (throwable instanceof SendTicketException) {
      return (SendTicketException) throwable;
    }

    return new SendTicketException(message, errorType, throwable);
  }
}
