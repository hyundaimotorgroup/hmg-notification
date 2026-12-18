package com.hmg.notification.backends.sms.model.nhn;

import java.util.List;
import lombok.Builder;

@Builder
public record SendSmsRequest(String body,
                             String sendNo,
                             String senderGroupingKey,
                             List<Recipient> recipientList) {

}
