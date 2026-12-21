package com.hmg.notification.base.common.dto.admin.model.resource.sector;

import com.hmg.notification.base.common.dto.sector.SectoredResource;
import java.util.Set;

public interface SectoredResourceRepresentative {

  Set<String> sectors();

  SectoredResource toResource();
}
