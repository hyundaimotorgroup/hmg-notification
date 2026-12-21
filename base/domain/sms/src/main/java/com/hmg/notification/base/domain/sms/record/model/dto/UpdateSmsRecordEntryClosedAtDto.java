package com.hmg.notification.base.domain.sms.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateSmsRecordEntryClosedAtDto(
    UUID entryId,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime canceledAt) {

}
