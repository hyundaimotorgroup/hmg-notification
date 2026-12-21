package com.hmg.notification.base.common.dto.whatsapp.model.record.crud;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

public interface UpdateWhatsAppRecordDeliveryReport {

  String vendorMessageId();

  WhatsAppRecordStatusType status();

  String vendorDeliveryResultCode();

  String vendorDeliveryResultStatus();

  String vendorDeliveryErrorCode();

  String vendorDeliveryErrorStatus();

  Long totalMessageParts();

  BigDecimal totalMessagePrice();

  String currency();

  String failedReason();

  ZonedDateTime doneAt();
}
