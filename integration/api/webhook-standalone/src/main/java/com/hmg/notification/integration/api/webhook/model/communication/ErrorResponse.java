package com.hmg.notification.integration.api.webhook.model.communication;

import com.hmg.notification.base.common.error.ErrorType;
import lombok.Builder;
import org.springframework.http.ResponseEntity;

@Builder
public record ErrorResponse(Integer resultCode, String description) {

  private static final String RESULT_CODE_HEADER = "X-HMG-NOTIFICATION-RESULT-CODE";

  public static ResponseEntity<ErrorResponse> buildResponseEntity(ErrorType errorType) {
    return buildResponseEntity(errorType, errorType.getMessage());
  }

  public static ResponseEntity<ErrorResponse> buildResponseEntity(ErrorType errorType, String description) {
    return ResponseEntity.status(errorType.getHttpStatus())
        .header(RESULT_CODE_HEADER, errorType.getResponseCode().toString())
        .body(
            ErrorResponse.builder()
                .resultCode(errorType.getResponseCode())
                .description(description)
                .build()
        );
  }
}
