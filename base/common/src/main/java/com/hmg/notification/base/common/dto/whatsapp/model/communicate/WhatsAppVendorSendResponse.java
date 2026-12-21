package com.hmg.notification.base.common.dto.whatsapp.model.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;

public interface WhatsAppVendorSendResponse {

  String bulkId();

  String vendorMessageId();

  Integer messageCount();

  WhatsAppRecordStatusType status();

  String vendorResultCode();

  String vendorResultStatus();

  String description();

}
