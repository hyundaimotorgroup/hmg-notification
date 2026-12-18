package com.hmg.notification.backends.admin.model.application.sms;

import com.hmg.notification.base.common.dto.admin.model.applications.sms.UpdateSmsApplicationSenderNumber;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateSmsApplicationSenderNumberDto(UUID applicationId, String senderNumber, SmsTargetType smsTargetType,
                                                  SmsTargetPropertyType smsTargetPropertyType,
                                                  Boolean internationalSendingEnabled)
    implements UpdateSmsApplicationSenderNumber {

}
