package com.hmg.notification.base.common.dto.admin.model.applications.sms;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.UUID;

public interface SmsApplication {

  UUID productId();

  ApplicationRegion applicationRegion();

  String name();

  String description();

  String senderNumber();

  String awsResourceName();

  Boolean internationalSendingEnabled();

  SmsTargetType smsTargetType();

  SmsTargetPropertyType smsTargetPropertyType();

}
