package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record UpdateAwsRecordStatusDto(
    String cspMessageId,
    Long recipientSeq,
    String cspMessageStatus,
    String cspResultCode,
    ZonedDateTime receiveDate,
    SmsTargetType smsTargetType,
    Integer totalMessageParts,
    Double totalMessagePrice,
    Double totalCarrierFee
) {

}
