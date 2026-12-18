package com.hmg.notification.base.common.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RecordPushSearchOptions(
    ZonedDateTime from,
    ZonedDateTime to,
    UUID productId,
    UUID applicationId,
    String query,
    String queryTarget,
    String status,
    int page,
    int size) {
}

