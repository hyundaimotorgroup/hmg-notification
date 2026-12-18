package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateKakaotalkRecordEntryClosedAtDto(
    UUID entryId,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt) {

}
