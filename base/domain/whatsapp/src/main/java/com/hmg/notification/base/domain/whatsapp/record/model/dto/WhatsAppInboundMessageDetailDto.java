package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppInboundMessageResult;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppInboundMessageDetailDto(
    Long id,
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
    ZonedDateTime createdAt,
    String createdBy
) implements WhatsAppInboundMessageResult {

}
