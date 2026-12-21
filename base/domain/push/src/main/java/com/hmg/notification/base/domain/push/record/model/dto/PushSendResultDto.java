package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushSendResultDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Integer recordId,
    PushRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason,
    String awsMessageId,
    Boolean ableToResend
) {

}
