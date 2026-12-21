package com.hmg.notification.integration.api.send.model.communication.email;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import lombok.Builder;

@Builder
public record BulkSendEmailRecordResponse(String email, Long bulkRecordNumber) implements BulkSendRecordResponse {

}
