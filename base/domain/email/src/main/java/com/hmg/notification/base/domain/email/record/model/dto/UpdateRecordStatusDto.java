package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateRecordStatusDto(
    UUID entryId,
    UUID productId,
    Integer recordId,
    String awsMessageId,
    EmailRecordStatusType status,
    ZonedDateTime timestamp,
    String failedReason
) {

}