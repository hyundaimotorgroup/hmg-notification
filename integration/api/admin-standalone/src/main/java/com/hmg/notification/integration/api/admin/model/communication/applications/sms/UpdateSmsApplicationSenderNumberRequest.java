package com.hmg.notification.integration.api.admin.model.communication.applications.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;

public record UpdateSmsApplicationSenderNumberRequest(String senderNumber, SmsTargetType smsTargetType, SmsTargetPropertyType smsTargetPropertyType, Boolean internationalSendingEnabled) {

}
