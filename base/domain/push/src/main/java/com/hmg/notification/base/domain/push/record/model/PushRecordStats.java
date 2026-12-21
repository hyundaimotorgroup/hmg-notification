package com.hmg.notification.base.domain.push.record.model;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import lombok.Builder;
import lombok.With;

@With
@Builder
public record PushRecordStats(
    PushRecordStatusType status,
    Long count
) {

}
