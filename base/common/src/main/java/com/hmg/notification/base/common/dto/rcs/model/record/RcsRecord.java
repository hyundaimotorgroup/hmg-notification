package com.hmg.notification.base.common.dto.rcs.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface RcsRecord {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  Long recordId();

  Long globalUniqueId();

  UUID templateId();

  String templateName();

  Long payloadId();

  RcsMessageMode messageMode();

  String sender();

  String trackingKey();

  String idempotencyKey();

  SendType sendType();

  String recipientNumber();

  Integer countryCode();

  RcsRecordStatusType status();

  RcsVendorTarget vendorTarget();

  String vendorRequestId();

  String vendorMessageId();

  ZonedDateTime requestedAt();

  ZonedDateTime submittedAt();

  ZonedDateTime deliveredAt();

  ZonedDateTime failedAt();

  ZonedDateTime seenAt();

  String vendorSendResultCode();

  String vendorSendResultStatus();

  String vendorDeliveryResultCode();

  String vendorDeliveryResultStatus();

  String vendorDeliveryErrorCode();

  String vendorDeliveryErrorStatus();

  Long totalMessageParts();

  BigDecimal totalMessagePrice();

  String currency();

  String trafficType();

  String failedReason();

  Boolean ableToResend();
}
