package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecord;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record EmailSendResultDto(
    SafeSearchByRecordDto safeSearch,
    EmailRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason,
    Boolean ableToResend,
    String awsMessageId) {

  public static EmailSendResultDto of(
      final EmailRecord record,
      final EmailRecordStatusType status,
      final String failedReason,
      final Boolean ableToResend,
      String awsMessageId) {
    return new EmailSendResultDto(
        new SafeSearchByRecordDto(record.entryId(), record.recordId(), record.productId(), record.applicationId()),
        status,
        ZonedDateTime.now(),
        failedReason,
        ableToResend,
        awsMessageId
    );
  }
}
