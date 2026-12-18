package com.hmg.notification.integration.api.push.model.communication.record;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import lombok.Builder;

@Builder
public record UpdateRecordStatusResponse(
    String recordEntryId, String deviceId, PushRecordStatusType status) {

}
