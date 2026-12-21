package com.hmg.notification.base.common.dto.rcs.model.record.crud;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import java.util.Map;
import java.util.UUID;

public interface CreateRcsRecord {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  Long globalUniqueId();

  UUID templateId();

  String templateName();
  
  Long payloadId();

  Map<String, String> parameter();

  SendType sendType();

  RcsMessageMode messageMode();

  String sender();

  String trackingKey();

  String idempotencyKey();

  String recipientNumber();

  Integer countryCode();

  RcsVendorTarget vendorTarget();

}