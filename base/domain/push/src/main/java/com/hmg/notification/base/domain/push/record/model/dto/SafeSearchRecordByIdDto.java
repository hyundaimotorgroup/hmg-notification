package com.hmg.notification.base.domain.push.record.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchRecordByIdDto(UUID applicationId, Integer recordId) {

}
