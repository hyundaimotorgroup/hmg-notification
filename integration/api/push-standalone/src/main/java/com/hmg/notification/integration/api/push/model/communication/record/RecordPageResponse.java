package com.hmg.notification.integration.api.push.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordPageResponse(
    List<RecordResponse> records, int size, int page, Boolean hasNext, Boolean hasPrevious) {

}
