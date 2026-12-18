package com.hmg.notification.base.domain.admin.resource.sector.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SectoredResourceDetailDto(
    UUID productId,
    ApplicationType applicationType,
    SectoredResourceType resourceType,
    UUID resourceId
) implements SectoredResource {

}
