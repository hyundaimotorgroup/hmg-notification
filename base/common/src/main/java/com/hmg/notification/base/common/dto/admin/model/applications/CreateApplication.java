package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.UUID;

public interface CreateApplication {

  UUID productId();

  VendorPayerResult vendorPayer();

  ApplicationRegion applicationRegion();

  VendorRegion vendorRegion();

  String name();

  String description();

  PhaseType phase();

}
