package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateQuality;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayloadResult;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record WhatsAppTemplateDto(
    UUID productId,
    UUID entryId,
    UUID applicationId,
    String vendorTemplateId,
    String sender,
    Long businessAccountId,
    String name,
    WhatsAppTemplateCategory category,
    WhatsAppTemplateLanguage language,
    String label,
    String description,
    String status,
    String statusReason,
    WhatsAppTemplateQuality quality,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppTemplatePayloadResult {

}
