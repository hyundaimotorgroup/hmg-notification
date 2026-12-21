package com.hmg.notification.integration.api.send.model.communication.push;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import lombok.Builder;

@Builder
public record BulkSendPushRecordResponse(
    String deviceId,
    Long bulkRecordNumber) implements BulkSendRecordResponse {

}
