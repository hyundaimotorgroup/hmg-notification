package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import java.util.UUID;

public record KakaotalkRecordMeteringVo(
    UUID productId,
    UUID applicationId,
    Long totalCount) {

  public BillingType billingType() {
    return BillingType.ALIMTALK;
  }

}
