package com.hmg.notification.base.domain.push.record.model.dto;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record PushRecordHistoryUpdateReadDto(Boolean read, ZonedDateTime readAt) {

}
