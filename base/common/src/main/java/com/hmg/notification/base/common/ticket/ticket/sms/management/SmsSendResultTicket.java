package com.hmg.notification.base.common.ticket.ticket.sms.management;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record SmsSendResultTicket(
    String messageId,
    Long recipientSeq,
    String messageStatus,
    String resultCode,
    ZonedDateTime receiveDate,
    SmsTargetType smsTargetType,
    Integer totalMessageParts,
    Double totalMessagePrice,
    Double totalCarrierFee
) {

}
