package com.hmg.notification.base.common.dto.rcs.model.record.crud;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface CreateRcsRecordEntry {

  UUID productId();

  UUID applicationId();

  UUID templateId();

  String templateName();

  String trackingKey();

  SendType sendType();

  RcsMessageMode messageMode();

  RcsVendorTarget vendorTarget();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

}