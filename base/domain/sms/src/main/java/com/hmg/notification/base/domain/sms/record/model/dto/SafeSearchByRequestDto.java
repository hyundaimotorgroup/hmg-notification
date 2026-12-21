package com.hmg.notification.base.domain.sms.record.model.dto;

import lombok.Builder;

@Builder
public record SafeSearchByRequestDto(String requestId, Long recipientSeq) {

}
