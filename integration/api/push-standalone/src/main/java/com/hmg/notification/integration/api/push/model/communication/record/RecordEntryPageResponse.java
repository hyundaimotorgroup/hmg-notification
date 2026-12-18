package com.hmg.notification.integration.api.push.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordEntryPageResponse(
    List<RecordEntryResponse> recordEntries, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

}
