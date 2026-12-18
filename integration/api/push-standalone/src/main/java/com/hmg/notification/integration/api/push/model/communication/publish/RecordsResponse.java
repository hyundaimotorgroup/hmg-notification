package com.hmg.notification.integration.api.push.model.communication.publish;

import com.hmg.notification.integration.api.push.model.communication.record.RecordResponse;
import java.util.List;
import lombok.Builder;

@Builder
public record RecordsResponse(List<RecordResponse> records) {

}
