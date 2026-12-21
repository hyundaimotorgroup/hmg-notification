package com.hmg.notification.base.common.dto.whatsapp.model.template;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateQuality;
import java.util.UUID;

public interface WhatsAppTemplatePayload {

  UUID entryId();

  UUID productId();

  UUID applicationId();

  String sender();

  Long businessAccountId();

  String vendorTemplateId();

  String name();

  WhatsAppTemplateCategory category();

  WhatsAppTemplateLanguage language();

  String label();

  String description();

  String status();

  String statusReason();

  WhatsAppTemplateQuality quality();
}
