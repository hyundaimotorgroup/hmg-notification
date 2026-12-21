package com.hmg.notification.integration.api.sms.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordPageResponse(
    List<RecordResponse> records, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

}
