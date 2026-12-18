package com.hmg.notification.base.common.dto.admin.model.billing;

import com.hmg.notification.base.common.utils.UuidUtils;
import io.micrometer.common.util.StringUtils;

public interface BillingKeyPlatform {

  byte[] getProductId();
  String getBillingKey();

  default String getCspBillingKey() {
    if (StringUtils.isBlank(this.getBillingKey()))
      return UuidUtils.byteArrayToUuid(this.getProductId()).toString();

    return UuidUtils.byteArrayToUuid(this.getProductId()) + ":" + this.getBillingKey();
  }

}
