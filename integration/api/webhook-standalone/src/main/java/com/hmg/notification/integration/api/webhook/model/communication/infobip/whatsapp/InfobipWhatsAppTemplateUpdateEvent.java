package com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp;

public record InfobipWhatsAppTemplateUpdateEvent(
    String messageTemplateId,
    String messageTemplateName,
    String messageTemplateLanguage,
    String timestamp,
    InfobipWhatsAppTemplateChange change,
    String entityId,
    String applicationId
) {

}
