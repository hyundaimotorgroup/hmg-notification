package com.hmg.notification.integration.api.email.model.communication.record;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record RecordEntryResponse(
    String recordId,
    String productId,
    String applicationId,
    String templateId,
    String templateName,
    String fromEmail,
    String sendType,
    String resendStatus,
    String resentByRecordId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
