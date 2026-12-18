package com.hmg.notification.base.domain.email.record.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByRecordEntryDto(UUID applicationId, UUID entryId, Long bulkRecordNumber) {

}
