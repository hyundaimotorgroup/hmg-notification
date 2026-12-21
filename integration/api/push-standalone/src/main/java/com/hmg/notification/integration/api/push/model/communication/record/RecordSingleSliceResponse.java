package com.hmg.notification.integration.api.push.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordSingleSliceResponse(
 List<RecordSingleResponse> records,
 Boolean hasNext,
 Boolean hasPrevious
) {
}
