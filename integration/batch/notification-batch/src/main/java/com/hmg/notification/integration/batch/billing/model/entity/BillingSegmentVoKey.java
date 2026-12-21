package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.util.UUID;

public record BillingSegmentVoKey(
    UUID productId,
    UUID applicationId,
    String billingKey,
    ApplicationRegion region,
    VendorType vendor,
    ApplicationType applicationType,
    BillingType billingType,
    String counterUnit) {

  public static BillingSegmentVoKey of(final BillingSegmentVo entity) {
    return new BillingSegmentVoKey(
        entity.productId(),
        entity.applicationId(),
        entity.billingKey(),
        entity.region(),
        entity.vendor(),
        entity.applicationType(),
        entity.billingType(),
        entity.counterUnit());
  }

}
