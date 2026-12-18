package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateRecordStatusDto(
    UUID productId,
    UUID entryId,
    Integer recordId,
    String awsMessageId,
    PushRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason,
    Boolean ableToResend
) {

}
