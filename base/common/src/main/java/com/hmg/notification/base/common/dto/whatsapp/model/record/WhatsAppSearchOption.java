package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.util.UUID;

public interface WhatsAppSearchOption {

  String recipient();

  String sender();

  UUID recordEntryId();

  WhatsAppRecordStatusType status();

  UUID templateId();

  String templateName();

}
