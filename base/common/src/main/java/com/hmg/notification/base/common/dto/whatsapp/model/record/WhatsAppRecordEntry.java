package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface WhatsAppRecordEntry {

  UUID productId();

  UUID applicationId();

  String trackingKey();

  UUID templateId();
  
  WhatsAppTemplateLanguage language();

  WhatsAppMessageMode messageMode();

  WhatsAppTargetType vendorTarget();

  SendType sendType();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  ZonedDateTime canceledAt();

}
