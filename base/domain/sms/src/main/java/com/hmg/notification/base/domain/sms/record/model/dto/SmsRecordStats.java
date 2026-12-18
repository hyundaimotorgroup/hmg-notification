package com.hmg.notification.base.domain.sms.record.model.dto;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import lombok.Builder;

@Builder
public record SmsRecordStats(
    SmsRecordStatusType status,
    Long count) {

}
