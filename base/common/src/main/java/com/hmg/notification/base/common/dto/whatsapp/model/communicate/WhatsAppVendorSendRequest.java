package com.hmg.notification.base.common.dto.whatsapp.model.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.infobip.model.WhatsAppMessage;
import java.util.Objects;
import java.util.UUID;

public interface WhatsAppVendorSendRequest {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  UUID templateId();

  Long recordId();

  String sender();

  String recipientNumber();

  String idempotencyKey();

  WhatsAppSendParameter parameter();

  WhatsAppTemplateLanguage language();

  String vendorMessageId();

  default String vendorTemplateName() {
    if (Objects.isNull(applicationId()) || Objects.isNull(templateId())) {
      return null;
    }
    return String.join(":", applicationId().toString(), templateId().toString());
  }

  WhatsAppMessage toInfobipRequest();

  WhatsAppMessage toInfobipRequest(String idempotencyKey);

}
