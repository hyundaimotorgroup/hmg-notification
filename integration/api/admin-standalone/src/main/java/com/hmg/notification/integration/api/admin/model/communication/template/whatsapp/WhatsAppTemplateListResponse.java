package com.hmg.notification.integration.api.admin.model.communication.template.whatsapp;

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