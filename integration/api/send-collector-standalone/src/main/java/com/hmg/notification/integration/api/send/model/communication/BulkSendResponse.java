package com.hmg.notification.integration.api.send.model.communication;

import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record BulkSendResponse<RECORD_RESPONSE extends BulkSendRecordResponse> (
    UUID recordId,
    Long accepted,
    Long rejected,
    List<RECORD_RESPONSE> records) {

}
