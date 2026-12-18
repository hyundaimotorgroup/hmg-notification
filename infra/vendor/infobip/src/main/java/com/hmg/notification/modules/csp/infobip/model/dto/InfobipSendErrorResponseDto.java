package com.hmg.notification.modules.csp.infobip.model.dto;

import java.util.List;

public record InfobipSendErrorResponseDto(
    String errorCode,
    String description,
    String action,
    List<Violation> violations) {

  public record Violation(String property, String violation) {

  }

}
