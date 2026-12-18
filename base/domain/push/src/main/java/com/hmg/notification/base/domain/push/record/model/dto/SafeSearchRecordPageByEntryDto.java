package com.hmg.notification.base.domain.push.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchRecordPageByEntryDto(
    UUID applicationId,
    UUID deviceId,
    UUID recordEntryId,
    Long bulkRecordNumber,
    ZonedDateTime from,
    ZonedDateTime to,
    PageRequest pageRequest) {

}
