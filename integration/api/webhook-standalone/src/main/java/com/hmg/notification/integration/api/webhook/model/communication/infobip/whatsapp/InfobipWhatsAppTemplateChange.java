package com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateQuality;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateUpdateEventType;

public record InfobipWhatsAppTemplateChange(
    WhatsAppTemplateUpdateEventType type,
    String newStatus,
    String reason,
    WhatsAppTemplateCategory previousCategory,
    WhatsAppTemplateCategory newCategory,
    WhatsAppTemplateQuality previousQualityScore,
    WhatsAppTemplateQuality newQualityScore
) {

}
