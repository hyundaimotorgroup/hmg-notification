package com.hmg.notification.integration.api.email.model.communication.record;

import lombok.Builder;
import lombok.With;

@With
@Builder
public record RecordStatsResponse(
    long requestAcceptCount,
    long requestSubmittingCount,
    long requestSubmittedCount,
    long deliveryCount,
    long deliveryFailureCount,
    long requestFailureCount,
    long cancelCount
) {

}
