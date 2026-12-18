package com.hmg.notification.integration.api.admin.model.communication.billing;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record BillingKeyResponse(
    String id,
    String productId,
    String billingKey,
    String description,
    Boolean deleted,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime deletedAt,
    String deletedBy
) {

}
