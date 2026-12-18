package com.hmg.notification.integration.api.send.model.communication.sms;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import lombok.Builder;

@Builder
public record BulkSendSmsRecordResponse(String receiverNumber, Long bulkRecordNumber) implements BulkSendRecordResponse {

}
