package com.hmg.notification.base.domain.admin.applications.rcs.model.dto;

import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record RcsApplicationDetailDto(
    UUID productId,
    UUID applicationId,
    String name,
    String description,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    Boolean enabled,
    String sender,
    String brand,
    VendorPayerDetailDto vendorPayer,
    RcsSenderUseCase useCase,
    @With Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements RcsApplicationResult {


  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.RCS)
        .resourceType(SectoredResourceType.APPLICATION)
        .resourceId(applicationId)
        .build();
  }

}
