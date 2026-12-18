package com.hmg.notification.base.common.dto.admin.model.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.time.ZonedDateTime;

public interface UnitPrice {

  Long id();

  ApplicationRegion region();

  VendorType vendor();

  ApplicationType applicationType();

  BillingType billingType();

  String countryCode();

  Float price();

  String currency();

  ZonedDateTime appliedFrom();

}
