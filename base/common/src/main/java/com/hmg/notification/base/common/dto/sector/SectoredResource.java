package com.hmg.notification.base.common.dto.sector;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import java.util.UUID;

public interface SectoredResource {

  UUID productId();

  ApplicationType applicationType();

  SectoredResourceType resourceType();

  UUID resourceId();

}
