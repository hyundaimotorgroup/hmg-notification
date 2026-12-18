package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.util.UUID;

public record SmsRecordMeteringVo(
    UUID productId,
    UUID applicationId,
    String billingKey,
    VendorType requestTarget,
    SmsType smsType,
    Integer countryCode,
    Long totalCount,
    Integer totalMessageParts,
    Double totalMessagePrice,
    Double totalCarrierFee) {

  public BillingType billingType() {
    if (smsType == SmsType.SMS) {
      if (countryCode == null || countryCode == 82) {
        return BillingType.SMS;
      } else if (countryCode == 1) {
        return BillingType.SMS_US;
      } else if (countryCode == 52) {
        return BillingType.SMS_MX;
      } else if (countryCode == 55) {
        return BillingType.SMS_BR;
      } else if (countryCode == 81) {
        return BillingType.SMS_JP;
      } else {
        throw new IllegalArgumentException("Invalid country code; " + countryCode);
      }
    } else if (smsType == SmsType.MMS) {
      return BillingType.MMS;
    } else {
      return BillingType.LMS;
    }
  }

}
