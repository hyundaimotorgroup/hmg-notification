package com.hmg.notification.base.domain.push.record;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record PushRecordUpdateSearchStatusReadEntity(
    Boolean read,
    ZonedDateTime readAt) {

}
