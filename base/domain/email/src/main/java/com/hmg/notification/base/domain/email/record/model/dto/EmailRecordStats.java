package com.hmg.notification.base.domain.email.record.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import lombok.Builder;

@Builder
public record EmailRecordStats(
    EmailRecordStatusType status,
    Long count
) {

}
