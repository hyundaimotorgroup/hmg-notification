package com.hmg.notification.base.common.dto.rcs.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface RcsRecordEntry {

  UUID productId();

  UUID applicationId();

  UUID templateId();

  String templateName();

  String trackingKey();

  RcsMessageMode messageMode();

  RcsVendorTarget vendorTarget();

  SendType sendType();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  ZonedDateTime canceledAt();

}