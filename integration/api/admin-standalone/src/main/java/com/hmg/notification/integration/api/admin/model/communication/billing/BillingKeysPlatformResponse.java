package com.hmg.notification.integration.api.admin.model.communication.billing;

import java.util.List;
import lombok.Builder;

@Builder
public record BillingKeysPlatformResponse(
    List<BillingKeyPlatformResponse> billingKeys,
    Boolean hasNext,
    Boolean hasPrevious
) {

}
