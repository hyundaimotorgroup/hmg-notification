package com.hmg.notification.backends.sms.model.dto;

import com.hmg.notification.base.common.dto.sms.model.optout.SmsOptOutedNumberResult;
import lombok.Builder;

@Builder
public record SmsOptOutedNumberDetailDto(
    String number,
    String createdAt
) implements SmsOptOutedNumberResult {

}
