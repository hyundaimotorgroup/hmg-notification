package com.hmg.notification.base.domain.push.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdatePushRecordEntryClosedAtDto(
    UUID entryId,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime canceledAt) {

}
