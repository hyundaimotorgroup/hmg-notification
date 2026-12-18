package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import lombok.With;

@With
public record BillingVo(
    Long id,
    UUID productId,
    UUID applicationId,
    String billingKey,
    ApplicationRegion region,
    VendorType vendor,
    ApplicationType applicationType,
    BillingType billingType,
    String countryCode,
    String counterUnit,
    BigDecimal counter,
    BigDecimal price,
    String currency,
    Integer year,
    Integer month) {

  public static BillingVo of(
      final BillingSegmentVoKey key,
      final BigDecimal counter,
      final String counterUnit,
      final BigDecimal preCalculatedPrice,
      final UnitPriceVo unitPrice,
      final String countryCode,
      final Integer year,
      final Integer month) {
    return new BillingVo(
        null,
        key.productId(),
        key.applicationId(),
        key.billingKey(),
        key.region(),
        key.vendor(),
        key.applicationType(),
        key.billingType(),
        countryCode,
        counterUnit,
        counter,
        preCalculatedPrice == null || Objects.equals(preCalculatedPrice, BigDecimal.ZERO)
            ? counter.multiply(unitPrice.price()) : preCalculatedPrice,
        unitPrice.currency(),
        year,
        month);
  }

}
