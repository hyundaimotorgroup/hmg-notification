package com.hmg.notification.integration.api.sms.model.communication.record;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record RecordEntryResponse(
    String recordId,
    String productId,
    String applicationId,
    String sendType,
    String templateId,
    String templateName,
    String type,
    String senderNumber,
    String optOutNumber,
    String optOutType,
    String messageSizeLimitPolicy,
    String resendStatus,
    String resentByRecordId,
    ZonedDateTime scheduledAt,
    ZonedDateTime publishedAt,
    String publishedBy,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime canceledAt) {

}
