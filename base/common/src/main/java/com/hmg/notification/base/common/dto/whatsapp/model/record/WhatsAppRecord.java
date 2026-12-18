package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface WhatsAppRecord {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  String trackingKey();

  String idempotencyKey();

  Long globalUniqueId();

  UUID templateId();

  String templateName();

  WhatsAppMessageMode messageMode();

  String sender();

  String recipientNumber();

  Integer countryCode();

  WhatsAppRecordStatusType status();

  WhatsAppTargetType vendorTarget();

  String vendorRequestId();

  String vendorMessageId();

  ZonedDateTime requestedAt();

  ZonedDateTime submittedAt();

  ZonedDateTime deliveredAt();

  ZonedDateTime failedAt();

  ZonedDateTime seenAt();

  String vendorResultCode();

  String vendorResultStatus();

  Long totalMessageParts();

  BigDecimal totalMessagePrice();

  String failedReason();

  Boolean ableToResend();

}
