package com.hmg.notification.base.common.dto.admin.model.applications.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.UUID;

public interface UpdateSmsApplicationSenderNumber {

  UUID applicationId();

  String senderNumber();

  SmsTargetType smsTargetType();

  SmsTargetPropertyType smsTargetPropertyType();

  Boolean internationalSendingEnabled();
}
