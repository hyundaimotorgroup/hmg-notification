package com.hmg.notification.integration.api.webhook.controller;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.HmgNotificationException;
import com.hmg.notification.integration.api.webhook.model.communication.ErrorResponse;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class ExceptionController {

  @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
  public ResponseEntity<ErrorResponse> handlerNotFoundHandler(NoResourceFoundException e) {
    log.warn("No such uri handler; ", e);
    return ErrorResponse.buildResponseEntity(ErrorType.URI_NOT_FOUND);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> httpRequestMethodNotSupportedHandler(HttpRequestMethodNotSupportedException e) {
    log.warn("Not allowed method; ", e);
    return ErrorResponse.buildResponseEntity(ErrorType.NOT_ALLOWED_METHOD);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> validationExceptionHandler(MethodArgumentNotValidException e) {
    log.warn("Validation failed in methodArgumentNotValid", e);
    final var reason = StringUtils.join(e.getFieldErrors().stream().map(FieldError::getDefaultMessage).toArray(), ", ");
    return ErrorResponse.buildResponseEntity(ErrorType.ARGUMENT_NOT_VALID, reason);
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ErrorResponse> validationExceptionHandler(HandlerMethodValidationException e) {
    var errors = e.getAllErrors().stream()
        .map(fieldError -> {
          var error = (FieldError) fieldError;
          return error.getField() + ": " + error.getDefaultMessage();
        })
        .toList();

    log.warn("Validation failed in HandlerMethodValidationException; {}", errors, e);
    return ErrorResponse.buildResponseEntity(ErrorType.PARAMETER_NOT_VALID, errors.toString());
  }

  @ExceptionHandler({MultipartException.class, MaxUploadSizeExceededException.class})
  public ResponseEntity<ErrorResponse> multipartExceptionHandler(MultipartException e) {
    log.warn("Multipart request error;", e);
    return ErrorResponse.buildResponseEntity(ErrorType.ARGUMENT_NOT_VALID, e.getMessage());
  }

  @ExceptionHandler({UnsupportedMediaTypeStatusException.class, HttpMediaTypeNotSupportedException.class})
  public ResponseEntity<ErrorResponse> unsupportedMediaTypeStatusExceptionHandler(Exception e) {
    log.warn("Unsupported media type;", e);
    return ErrorResponse.buildResponseEntity(ErrorType.MEDIA_TYPE_NOT_VALID);
  }

  @ExceptionHandler(HmgNotificationException.class)
  public ResponseEntity<ErrorResponse> hmgNotificationExceptionHandler(HmgNotificationException e) {
    final var message = "Handled error(HmgNotificationException) message is responded";
    boolean is5xxError = Optional.ofNullable(e.getErrorType())
        .map(ErrorType::getHttpStatus)
        .map(HttpStatus::is5xxServerError)
        .orElse(false);

    if (is5xxError) {
      log.error(message, e);
    } else {
      log.warn(message, e);
    }

    return ErrorResponse.buildResponseEntity(e.getErrorType());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> otherExceptionHandler(Exception e) {
    log.error("Unknown issue error message is responded", e);
    return ErrorResponse.buildResponseEntity(ErrorType.UNKNOWN_ERROR);
  }
}
