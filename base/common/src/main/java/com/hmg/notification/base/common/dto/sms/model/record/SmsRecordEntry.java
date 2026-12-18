package com.hmg.notification.base.common.dto.sms.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface SmsRecordEntry {

  UUID entryId();

  UUID productId();

  UUID applicationId();

  SendType sendType();

  UUID templateId();

  String templateName();

  String type();

  SmsDeliveryType deliveryType();

  String senderNumber();

  String optOutNumber();

  SmsOptOutType optOutType();

  ZonedDateTime scheduledAt();

  MessageSizeLimitPolicy messageSizeLimitPolicy();

  ZonedDateTime canceledAt();
}
