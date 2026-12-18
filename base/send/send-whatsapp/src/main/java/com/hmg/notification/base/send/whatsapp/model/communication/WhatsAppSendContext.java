package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import java.util.UUID;

public record WhatsAppSendContext(
    WhatsAppApplicationResult application,
    UUID templateId,
    WhatsAppTemplateLanguage language,
    String trackingKey) {

  public static WhatsAppSendContext of(
      final WhatsAppApplicationResult application,
      final UUID templateId,
      final WhatsAppTemplateLanguage language,
      final String trackingKey) {
    return new WhatsAppSendContext(application, templateId, language, trackingKey);
  }
}