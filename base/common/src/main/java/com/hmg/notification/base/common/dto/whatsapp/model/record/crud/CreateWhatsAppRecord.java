package com.hmg.notification.base.common.dto.whatsapp.model.record.crud;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendParameter;
import java.util.UUID;

public interface CreateWhatsAppRecord {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  String idempotencyKey();

  String trackingKey();

  Long globalUniqueId();

  UUID templateId();

  String templateName();

  WhatsAppSendParameter parameter();

  WhatsAppTemplateLanguage language();

  WhatsAppMessageMode messageMode();

  SendType sendType();

  String sender();

  String recipientNumber();

  Integer countryCode();

  WhatsAppTargetType vendorTarget();

}
