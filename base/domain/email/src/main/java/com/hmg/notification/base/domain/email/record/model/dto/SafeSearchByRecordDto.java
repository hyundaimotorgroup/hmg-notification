package com.hmg.notification.base.domain.email.record.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByRecordDto(UUID entryId, Integer recordId, UUID productId, UUID applicationId) {

}
