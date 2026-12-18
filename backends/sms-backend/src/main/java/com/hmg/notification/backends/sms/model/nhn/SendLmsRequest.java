package com.hmg.notification.backends.sms.model.nhn;

import java.util.List;
import lombok.Builder;

@Builder
public record SendLmsRequest(String title,
                             String body,
                             String sendNo,
                             String senderGroupingKey,
                             List<Recipient> recipientList) {

}
