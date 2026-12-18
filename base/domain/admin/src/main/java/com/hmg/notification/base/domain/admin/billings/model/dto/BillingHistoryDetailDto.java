package com.hmg.notification.base.domain.admin.billings.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingHistory;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record BillingHistoryDetailDto(
    Long id,
    UUID productId,
    String productName,
    UUID applicationId,
    String billingKey,
    ApplicationRegion region,
    VendorType vendor,
    ApplicationType applicationType,
    BillingType billingType,
    String countryCode,
    String counterUnit,
    String counter,
    String price,
    String currency,
    ZonedDateTime createdAt,
    ZonedDateTime updatedAt
) implements BillingHistory {

}
