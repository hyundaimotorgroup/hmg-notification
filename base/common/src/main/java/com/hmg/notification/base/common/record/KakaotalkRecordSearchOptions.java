package com.hmg.notification.base.common.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkRecordSearchOptions(
    ZonedDateTime from,
    ZonedDateTime to,
    String recipient,
    String sender,
    UUID recordId,
    UUID templateId,
    String templateName,
    String status,
    int page,
    int size) {

}
