package com.hmg.notification.integration.api.admin.model.communication.billing;

import java.util.List;
import lombok.Builder;

@Builder
public record BillingKeysResponse(
    List<BillingKeyResponse> billingKeys,
    Boolean hasNext,
    Boolean hasPrevious
) {

}
