package com.hmg.notification.base.domain.email.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateEmailRecordEntryClosedAtDto(
    UUID entryId,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime canceledAt) {

}
