package com.hmg.notification.base.domain.email.record.model.dto;

import lombok.Builder;

@Builder
public record SafeSearchByMessage(String messageId, String recipientEmail) {

}
