package com.hmg.notification.base.domain.admin.billings.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.billing.UnitPrice;
import java.time.ZonedDateTime;

public record UnitPriceDetailDto(
    Long id,
    ApplicationRegion region,
    VendorType vendor,
    ApplicationType applicationType,
    BillingType billingType,
    String countryCode,
    Float price,
    String currency,
    ZonedDateTime appliedFrom
) implements UnitPrice {

}
