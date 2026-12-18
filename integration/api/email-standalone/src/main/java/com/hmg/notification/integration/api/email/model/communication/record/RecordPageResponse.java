package com.hmg.notification.integration.api.email.model.communication.record;

import java.util.List;
import lombok.Builder;

@Builder
public record RecordPageResponse(
    List<RecordResponse> records, Integer page, Integer size, Long totalItems) {

}
