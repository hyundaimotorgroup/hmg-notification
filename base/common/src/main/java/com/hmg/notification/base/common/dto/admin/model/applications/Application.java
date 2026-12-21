package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import java.util.UUID;

public interface Application extends SectoredResourceRepresentative {

  UUID productId();

  ApplicationRegion applicationRegion();

  VendorRegion vendorRegion();

  String name();

  String description();

  Boolean enabled();

}
