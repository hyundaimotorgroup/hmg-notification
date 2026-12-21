package com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template;

import java.util.List;
import lombok.Builder;

@Builder
public record WhatsAppTemplateListResponse(
    List<WhatsAppTemplateResponse> templates,
    Boolean hasNext,
    Boolean hasPrevious,
    long totalCount
) {

}