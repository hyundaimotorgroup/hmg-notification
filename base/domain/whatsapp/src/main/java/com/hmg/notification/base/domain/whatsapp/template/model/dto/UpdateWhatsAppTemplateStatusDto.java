package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateQuality;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateUpdateEventType;
import lombok.Builder;

@Builder
public record UpdateWhatsAppTemplateStatusDto(
    WhatsAppTemplateUpdateEventType type,
    String newStatus,
    String reason,
    WhatsAppTemplateCategory newCategory,
    WhatsAppTemplateQuality newQualityScore
) {

}
