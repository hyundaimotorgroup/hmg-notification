package com.hmg.notification.base.domain.whatsapp.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppRecordEntryDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    String trackingKey,
    UUID templateId,
    WhatsAppTemplateLanguage language,
    SendType sendType,
    WhatsAppMessageMode messageMode,
    WhatsAppTargetType vendorTarget,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    ZonedDateTime publishedAt,
    String publishedBy) implements WhatsAppRecordEntryResult {

}
