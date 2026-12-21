package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdatePushRecordStatusDto(
    UUID applicationId, UUID recordEntryId, UUID deviceId, PushRecordStatusType status) {

}
