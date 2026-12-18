package com.hmg.notification.base.domain.sms.record.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByRecordDto(Integer recordId, UUID applicationId) {

}
