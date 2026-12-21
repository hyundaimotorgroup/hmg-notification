package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppInboundMessage;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public record CreateWhatsAppInboundMessageDto(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long recordId,
    String sender,
    String recipientNumber,
    String vendorMessageId,
    String messageJson,
    ZonedDateTime receivedAt,
    BigDecimal totalMessagePrice,
    String currency
) implements CreateWhatsAppInboundMessage {

  public static CreateWhatsAppInboundMessageDto of(
      final UUID productId,
      final UUID applicationId,
      final UUID recordEntryId,
      final Long recordId,
      final String from,
      final String to,
      final String vendorMessageId,
      final String messageJson,
      final ZonedDateTime receivedAt,
      final BigDecimal totalMessagePrice,
      final String currency) {
    return new CreateWhatsAppInboundMessageDto(
        productId,
        applicationId,
        recordEntryId,
        recordId,
        from,
        to,
        vendorMessageId,
        messageJson,
        receivedAt,
        totalMessagePrice,
        currency
    );
  }
}
