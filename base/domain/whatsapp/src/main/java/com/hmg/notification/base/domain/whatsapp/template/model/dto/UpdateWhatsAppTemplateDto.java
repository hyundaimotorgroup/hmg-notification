package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import lombok.Builder;

@Builder
public record UpdateWhatsAppTemplateDto(
    WhatsAppTemplateCategory category,
    WhatsAppTemplateStructure structure,
    String label
) {

}
