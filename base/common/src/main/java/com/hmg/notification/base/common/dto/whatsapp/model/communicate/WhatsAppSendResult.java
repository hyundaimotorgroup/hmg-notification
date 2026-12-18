package com.hmg.notification.base.common.dto.whatsapp.model.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;

public interface WhatsAppSendResult {

  Long globalUniqueId();

  String recipientNumber();

  WhatsAppRecordStatusType status();

}
