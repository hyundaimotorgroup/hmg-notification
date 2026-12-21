package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import java.util.Set;
import lombok.Builder;

@Builder
public record SearchWhatsAppTemplateDto(
    String businessAccountId,
    String sender,
    String name,
    String label,
    String status,
    Set<String> sectors,
    Integer page,
    Integer size
) {

}
