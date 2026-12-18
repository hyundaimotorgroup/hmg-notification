package com.hmg.notification.base.domain.whatsapp.schedule.model.dto;

import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecord;
import com.hmg.notification.base.common.dto.whatsapp.model.schedule.WhatsAppMessageSchedule;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateWhatsAppMessageScheduleDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    UUID templateId,
    ZonedDateTime scheduledAt) implements WhatsAppMessageSchedule {

  public static CreateWhatsAppMessageScheduleDto of(
      final WhatsAppRecordEntryResult recordEntry,
      final UUID templateId,
      final ZonedDateTime scheduledAt) {
    return CreateWhatsAppMessageScheduleDto.builder()
        .entryId(recordEntry.entryId())
        .productId(recordEntry.productId())
        .applicationId(recordEntry.applicationId())
        .templateId(templateId)
        .scheduledAt(scheduledAt)
        .build();
  }

}
