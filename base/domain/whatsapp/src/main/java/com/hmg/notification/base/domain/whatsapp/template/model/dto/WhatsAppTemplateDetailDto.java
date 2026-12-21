package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record WhatsAppTemplateDetailDto(
    UUID productId,
    UUID entryId,
    String sender,
    String name,
    WhatsAppTemplateCategory category,
    WhatsAppTemplateLanguage language,
    String label,
    String description,
    WhatsAppTemplateStructure structure,
    String status,
    String statusReason,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
