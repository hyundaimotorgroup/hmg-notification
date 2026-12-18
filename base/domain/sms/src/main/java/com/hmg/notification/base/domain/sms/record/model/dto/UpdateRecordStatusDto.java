package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateRecordStatusDto(
    UUID entryId,
    Integer recordId,
    PhoneNumberBasedRecordIdentifier identifier,
    SmsRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason,
    Boolean ableToResend
) {

}