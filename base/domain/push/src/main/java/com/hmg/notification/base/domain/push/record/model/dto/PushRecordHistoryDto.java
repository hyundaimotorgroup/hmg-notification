package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistory;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordHistoryDto(
    UUID entryId,
    Integer recordId,
    Long collectorId,
    Long recordSequence,
    String locale,
    UUID deviceId,
    PlatformType platform,
    String payload,
    String alias,
    String token,
    PushRecordStatusType status,
    ZonedDateTime deliveredAt,
    ZonedDateTime readAt,
    ZonedDateTime openedAt,
    Set<String> tags) implements PushRecordHistory {

}
