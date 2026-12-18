package com.hmg.notification.integration.api.push.model.communication.record;

import java.util.UUID;
import lombok.Builder;

@Builder
public record RecordHistoryUpdateResponse(
    UUID recordId,
    Boolean updated) {

}
