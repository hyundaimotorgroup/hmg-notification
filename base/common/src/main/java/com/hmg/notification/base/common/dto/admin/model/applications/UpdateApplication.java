package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.UUID;

public interface UpdateApplication {

  UUID applicationId();

  String name();

  String description();

  ApplicationRegion region();

  VendorPayerResult vendorPayer();

  VendorRegion vendorRegion();
}
