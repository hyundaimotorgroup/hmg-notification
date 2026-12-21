package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateKakaotalkRecordEntryDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt) {

}
