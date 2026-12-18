package com.hmg.notification.integration.batch.billing.model.communicate;

import lombok.Builder;

@Builder
public record GetHistoryResponse(
    String resultDate,
    String resultCode,
    String resultCodeName) {

}
