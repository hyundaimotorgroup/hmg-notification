package com.hmg.notification.integration.batch.billing.model.entity;

import java.util.UUID;

public record BillingKeyVo(
    UUID id,
    UUID productId,
    String billingKey
) {

}
