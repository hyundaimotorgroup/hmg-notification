package com.hmg.notification.base.common.dto.rcs.model.record.crud;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

public interface UpdateRcsRecordDeliveryReport {

  String vendorMessageId();

  RcsRecordStatusType status();

  String vendorDeliveryResultCode();

  String vendorDeliveryResultStatus();

  String vendorDeliveryErrorCode();

  String vendorDeliveryErrorStatus();

  Long totalMessageParts();

  BigDecimal totalMessagePrice();

  String currency();

  String trafficType();

  String failedReason();

  ZonedDateTime doneAt();



}
