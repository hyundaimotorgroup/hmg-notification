package com.hmg.notification.base.send.rcs.model.communication;

import java.util.Map;

public record RcsRecipientDto(
    String recipientNumber,
    String idempotencyKey,
    Map<String, String> parameters) {

  public static RcsRecipientDto of(
      final String recipientNumber,
      final String idempotencyKey,
      final Map<String, String> parameters) {
    return new RcsRecipientDto(recipientNumber, idempotencyKey, parameters);
  }
}