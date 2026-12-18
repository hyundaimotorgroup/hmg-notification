package com.hmg.notification.base.common.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SingleRecordSearchOptions(
    ZonedDateTime from,
    ZonedDateTime to,
    UUID recordId,
    int recordNumber) {

}
