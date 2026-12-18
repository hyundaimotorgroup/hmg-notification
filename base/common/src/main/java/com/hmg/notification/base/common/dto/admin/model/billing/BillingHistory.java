package com.hmg.notification.base.common.dto.admin.model.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.util.UUID;

public interface BillingHistory {

  Long id();

  UUID productId();

  String productName();

  ApplicationRegion region();

  ApplicationType applicationType();

  String billingKey();

  BillingType billingType();

  VendorType vendor();

  String counter();

  String counterUnit();

  String price();

  String currency();

}
