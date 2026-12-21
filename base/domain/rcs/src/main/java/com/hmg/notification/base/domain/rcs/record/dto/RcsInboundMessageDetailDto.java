package com.hmg.notification.base.domain.rcs.record.dto;

import com.hmg.notification.base.common.dto.rcs.model.record.RcsInboundMessageResult;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RcsInboundMessageDetailDto(
    Long id,
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long recordId,
    String vendorMessageId,
    String sender,
    String recipientNumber,
    String messageJson,
    ZonedDateTime receivedAt,
    BigDecimal totalMessagePrice,
    String currency,
    String trafficType,
    ZonedDateTime createdAt,
    String createdBy
) implements RcsInboundMessageResult {

}
