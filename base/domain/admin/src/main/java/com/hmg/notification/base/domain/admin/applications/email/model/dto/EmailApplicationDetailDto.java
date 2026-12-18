package com.hmg.notification.base.domain.admin.applications.email.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record EmailApplicationDetailDto(
    UUID productId,
    UUID applicationId,
    String name,
    String description,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    Boolean enabled,
    String fromArn,
    String fromEmail,
    String fromName,
    Set<String> sectors,
    VendorPayerDetailDto vendorPayer,
    Boolean isDomainOnly,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements EmailApplicationResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.EMAIL)
        .resourceType(SectoredResourceType.APPLICATION)
        .resourceId(applicationId)
        .build();
  }
}
