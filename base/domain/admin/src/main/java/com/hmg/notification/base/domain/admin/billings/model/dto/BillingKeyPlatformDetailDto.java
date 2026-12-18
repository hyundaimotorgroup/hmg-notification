package com.hmg.notification.base.domain.admin.billings.model.dto;

import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyPlatformResult;
import lombok.Builder;

@Builder(toBuilder = true)
public record BillingKeyPlatformDetailDto(
    String id,
    String productId,
    String productName,
    String billingKey,
    String cspBillingKey,
    String description,
    String sendType
) implements BillingKeyPlatformResult {
}
