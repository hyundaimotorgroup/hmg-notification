package com.hmg.notification.base.common.record;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordSearchOptions(
    Integer recordNumber,
    ZonedDateTime from,
    ZonedDateTime to,
    String recipient,
    String sender,
    String optOutNumber,
    UUID recordId,
    UUID templateId,
    String templateName,
    String status, // TODO: Must be changed into Enum type
    List<SmsType> smsType,
    String billingKey,
    int page,
    int size) {

}
