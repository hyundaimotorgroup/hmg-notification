package com.hmg.notification.base.domain.sms.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByRecordEntryDto(
    UUID applicationId, UUID recordEntryId, ZonedDateTime from, ZonedDateTime to, PageRequest pageRequest) {

}
