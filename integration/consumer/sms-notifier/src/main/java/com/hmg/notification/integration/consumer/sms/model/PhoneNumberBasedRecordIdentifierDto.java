package com.hmg.notification.integration.consumer.sms.model;

import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import lombok.Builder;

@Builder
public record PhoneNumberBasedRecordIdentifierDto(String requestId, Long recipientSeq) implements
    PhoneNumberBasedRecordIdentifier {
}
