package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.Set;
import java.util.UUID;

public interface RegisterApplication {

  UUID productId();

  ApplicationRegion applicationRegion();

  VendorRegion vendorRegion();

  String name();

  String description();

  PhaseType phase();

  VendorPayerResult vendorPayer();

  Set<String> sectors();

  CreateApplication toCreateApplication();
}
