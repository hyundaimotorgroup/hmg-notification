package com.hmg.notification.base.domain.admin.resource.owner.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.ResourceOwnerResult;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import java.time.ZonedDateTime;
import java.util.UUID;

public record ResourceOwnerDetailDto(
    Long id,
    String resource,
    String referenceId,
    ApplicationRegion region,
    VendorType vendor,
    String payer,
    ResourceType resourceType,
    UUID ownerProductId,
    Boolean isRegisteredByNotification,
    ZonedDateTime registeredAt,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements ResourceOwnerResult {

}
