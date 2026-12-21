package com.hmg.notification.integration.api.sms.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordEntryPageResponse(
    List<RecordEntryResponse> entries, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

}
