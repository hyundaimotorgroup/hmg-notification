package com.hmg.notification.base.common.dto.whatsapp.model.record.crud;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.math.BigDecimal;

public interface UpdateWhatsAppRecordAfterSend {

  Long recordId();

  WhatsAppRecordStatusType status();

  String vendorRequestId();

  String vendorMessageId();

  String vendorResultCode();

  String vendorResultStatus();

  Long totalMessageParts();

  BigDecimal totalMessagePrice();

  String failedReason();

}
