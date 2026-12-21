package com.hmg.notification.integration.api.admin.model.communication.billing;

import lombok.Builder;

@Builder
public record BillingKeyPlatformResponse(
    String id,
    String productId,
    String productName,
    String billingKey,
    String cspBillingKey,
    String description,
    String sendType
) {

}
