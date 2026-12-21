package com.hmg.notification.integration.api.send.model.communication.push;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import lombok.Builder;

@Builder
public record BulkSendPushUserIdRecordResponse(String userId, String type, Long bulkRecordNumber) implements BulkSendRecordResponse {

}
