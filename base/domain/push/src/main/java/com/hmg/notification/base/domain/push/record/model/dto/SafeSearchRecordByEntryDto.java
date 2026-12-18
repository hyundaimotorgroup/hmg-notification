package com.hmg.notification.base.domain.push.record.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchRecordByEntryDto(UUID applicationId, UUID recordEntryId, UUID deviceId) {

}
