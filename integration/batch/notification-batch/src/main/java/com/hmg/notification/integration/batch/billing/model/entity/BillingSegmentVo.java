package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.math.BigDecimal;
import java.util.UUID;

public record BillingSegmentVo(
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
    BigDecimal preCalculatedPrice,
    String segment,
    String status,
    String failedReason) {

  public static BillingSegmentVo of(
      final SmsRecordMeteringVo sms,
      final ApplicationRegion region,
      final String segment) {
    return new BillingSegmentVo(
        sms.productId(),
        sms.applicationId(),
        sms.billingKey(),
        region,
        sms.requestTarget(),
        ApplicationType.SMS,
        sms.billingType(),
        sms.countryCode() == null ? null : sms.countryCode().toString(),
        "COUNT",
        BigDecimal.valueOf(sms.totalCount().doubleValue()),
        sms.totalCarrierFee() == null ?
        null :
        BigDecimal.valueOf(sms.totalCarrierFee() + sms.totalMessagePrice()),
        segment,
        "SUCCESS",
        null);
  }

  public static BillingSegmentVo of(
      final KakaotalkRecordMeteringVo kakaotalk,
      final ApplicationRegion region,
      final String segment) {
    return new BillingSegmentVo(
        kakaotalk.productId(),
        kakaotalk.applicationId(),
        "",
        region,
        VendorType.NHN,
        ApplicationType.KAKAOTALK,
        kakaotalk.billingType(),
        "",
        "COUNT",
        BigDecimal.valueOf(kakaotalk.totalCount().doubleValue()),
        null,
        segment,
        "SUCCESS",
        null);
  }
}
