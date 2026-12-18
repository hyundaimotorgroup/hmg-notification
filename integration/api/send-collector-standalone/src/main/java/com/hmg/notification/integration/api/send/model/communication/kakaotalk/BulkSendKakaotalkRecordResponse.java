package com.hmg.notification.integration.api.send.model.communication.kakaotalk;

import com.hmg.notification.integration.api.send.model.communication.BulkSendRecordResponse;
import lombok.Builder;

@Builder
public record BulkSendKakaotalkRecordResponse(String receiverNumber, Long bulkRecordNumber) implements BulkSendRecordResponse {

}
