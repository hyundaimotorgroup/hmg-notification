package com.hmg.notification.backends.admin.model.application;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.ApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.TypedApplicationResult;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.admin.resource.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record TypedApplicationDetailDto(
    ApplicationType type,
    UUID applicationId,
    UUID productId,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    String name,
    String description,
    Boolean enabled,
    VendorPayerResult vendorPayer,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements TypedApplicationResult {

  public static TypedApplicationDetailDto of(
      final ApplicationType type,
      final ApplicationResult application) {
    return TypedApplicationDetailDto.builder()
        .type(type)
        .applicationId(application.applicationId())
        .productId(application.productId())
        .name(application.name())
        .description(application.description())
        .applicationRegion(application.applicationRegion())
        .enabled(application.enabled())
        .sectors(application.sectors())
        .vendorPayer(application.vendorPayer())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(type)
        .resourceType(SectoredResourceType.APPLICATION)
        .resourceId(applicationId)
        .build();
  }
}
