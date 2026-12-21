package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecord;
import java.time.ZonedDateTime;

public record SmsSendResultDto(
    SafeSearchByRecordDto safeSearch,
    SmsRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason,
    Boolean ableToResend,
    PhoneNumberBasedRecordIdentifier identifier,
    SmsRecord record) {
  public static SmsSendResultDto of(
      final SmsRecord record,
      final SmsRecordStatusType status,
      final String failedReason,
      final Boolean ableToResend,
      final PhoneNumberBasedRecordIdentifier identifier) {
    return new SmsSendResultDto(
        new SafeSearchByRecordDto(record.recordId(), record.applicationId()),
        status,
        ZonedDateTime.now(),
        failedReason,
        ableToResend,
        identifier,
        record
    );
  }

}
