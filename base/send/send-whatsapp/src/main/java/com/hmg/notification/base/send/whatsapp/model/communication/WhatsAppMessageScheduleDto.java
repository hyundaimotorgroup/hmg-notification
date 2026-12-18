package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.schedule.WhatsAppMessageSchedule;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppMessageScheduleDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    ZonedDateTime scheduledAt
) implements WhatsAppMessageSchedule {

  public static WhatsAppMessageScheduleDto of(final WhatsAppRecordEntryResult recordEntry) {
    return WhatsAppMessageScheduleDto.builder()
        .entryId(recordEntry.entryId())
        .productId(recordEntry.productId())
        .applicationId(recordEntry.applicationId())
        .templateId(recordEntry.templateId())
        .scheduledAt(recordEntry.scheduledAt())
        .build();
  }
}
