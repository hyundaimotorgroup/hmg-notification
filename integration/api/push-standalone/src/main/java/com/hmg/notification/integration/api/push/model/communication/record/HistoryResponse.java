package com.hmg.notification.integration.api.push.model.communication.record;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record HistoryResponse(
    UUID recordId,
    String locale,
    UUID deviceId,
    PlatformType platform,
    @JsonRawValue String payload,
    PushRecordStatusType status,
    ZonedDateTime deliveredAt,
    Set<String> tags) {

}
