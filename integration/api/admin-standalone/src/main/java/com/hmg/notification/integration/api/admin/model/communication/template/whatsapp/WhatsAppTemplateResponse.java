package com.hmg.notification.integration.api.admin.model.communication.template.whatsapp;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record WhatsAppTemplateResponse(
    UUID templateId,
    UUID productId,
    String senderNumber,
    Long businessAccountId,
    String name,
    WhatsAppTemplateCategory category,
    WhatsAppTemplateLanguage language,
    String label,
    String description,
    String status,
    String statusReason,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
