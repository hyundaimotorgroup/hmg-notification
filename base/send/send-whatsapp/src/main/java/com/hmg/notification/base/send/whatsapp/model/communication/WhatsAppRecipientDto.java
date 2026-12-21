package com.hmg.notification.base.send.whatsapp.model.communication;

public record WhatsAppRecipientDto(
    String recipientNumber,
    String idempotencyKey,
    WhatsAppSendParameterDto parameter) {

  public static WhatsAppRecipientDto of(
      final String recipientNumber,
      final String idempotencyKey,
      final WhatsAppSendParameterDto parameter) {
    return new WhatsAppRecipientDto(recipientNumber, idempotencyKey, parameter);
  }
}