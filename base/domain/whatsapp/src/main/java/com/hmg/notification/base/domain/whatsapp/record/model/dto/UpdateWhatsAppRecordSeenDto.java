package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.UpdateWhatsAppRecordSeen;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record UpdateWhatsAppRecordSeenDto(
    String vendorMessageId,
    ZonedDateTime seenAt
) implements UpdateWhatsAppRecordSeen {

}
