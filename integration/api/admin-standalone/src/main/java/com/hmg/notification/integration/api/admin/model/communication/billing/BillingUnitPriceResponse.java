package com.hmg.notification.integration.api.admin.model.communication.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.time.ZonedDateTime;

public record BillingUnitPriceResponse(
    Long id,
    ApplicationType applicationType,
    VendorType vendor,
    ApplicationRegion region,
    BillingType billingType,
    String countryCode,
    Float price,
    String currency,
    ZonedDateTime appliedFrom,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
