package com.hmg.notification.base.common.dto.admin.model.applications.sms;

import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.RegisterApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.UUID;

public interface RegisterSmsApplication extends RegisterApplication {

  UUID productId();

  String name();

  String description();

  String senderNumber();

  String awsResourceName();

  Boolean internationalSendingEnabled();

  SmsTargetType smsTargetType();

  SmsTargetPropertyType smsTargetPropertyType();

}
