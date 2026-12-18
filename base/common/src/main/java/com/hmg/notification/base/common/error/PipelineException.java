package com.hmg.notification.base.common.error;

public class PipelineException extends BackendException {

  protected PipelineException(String message, ErrorType errorType, Throwable throwable) {
    super(message, errorType, throwable);
  }

  protected PipelineException(String message, ErrorType errorType) {
    super(message, errorType);
  }

  public static PipelineException of(String message, ErrorType errorType) {
    return new PipelineException(message, errorType);
  }

  public static PipelineException of(String message, ErrorType errorType, Throwable throwable) {
    return new PipelineException(message, errorType, throwable);
  }
}
