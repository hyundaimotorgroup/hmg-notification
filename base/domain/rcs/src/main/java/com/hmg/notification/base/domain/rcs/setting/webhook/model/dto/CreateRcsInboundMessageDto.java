package com.hmg.notification.base.domain.rcs.setting.webhook.model.dto;

import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsInboundMessage;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateRcsInboundMessageDto(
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
    String currency,
    String trafficType
) implements CreateRcsInboundMessage {

  public static CreateRcsInboundMessageDto of(
      final UUID productId,
      final UUID applicationId,
      final UUID recordEntryId,
      final Long recordId,
      final String sender,
      final String recipientNumber,
      final String vendorMessageId,
      final String messageJson,
      final ZonedDateTime receivedAt,
      final BigDecimal totalMessagePrice,
      final String currency,
      final String trafficType
  ) {
    return CreateRcsInboundMessageDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordId(recordId)
        .sender(sender)
        .recipientNumber(recipientNumber)
        .vendorMessageId(vendorMessageId)
        .messageJson(messageJson)
        .receivedAt(receivedAt)
        .totalMessagePrice(totalMessagePrice)
        .currency(currency)
        .trafficType(trafficType)
        .build();
  }
}
