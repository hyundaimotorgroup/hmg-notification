package com.hmg.notification.integration.api.push.model.communication.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RecordEntryResponse(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    String sendType,
    UUID templateId,
    String templateName,
    String resendStatus,
    UUID resentByRecordId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime canceledAt) {

}
