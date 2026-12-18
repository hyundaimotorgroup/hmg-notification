package com.hmg.notification.base.domain.admin.billings.model.dto;

import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record BillingKeyDetailDto(
    UUID id,
    UUID productId,
    String billingKey,
    String description,
    Boolean deleted,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime deletedAt,
    String deletedBy
)
    implements BillingKeyResult {
}
