package com.hmg.notification.integration.api.email.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordEntryPageResponse(
    List<? extends RecordEntryResponse> entries, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

}
