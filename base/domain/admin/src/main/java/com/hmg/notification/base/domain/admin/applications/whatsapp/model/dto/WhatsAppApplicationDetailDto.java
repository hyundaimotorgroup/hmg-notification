package com.hmg.notification.base.domain.admin.applications.whatsapp.model.dto;

import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record WhatsAppApplicationDetailDto(
    UUID productId,
    UUID applicationId,
    String name,
    String description,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    Boolean enabled,
    String sender,
    Long businessAccountId,
    VendorPayerDetailDto vendorPayer,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppApplicationResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.WHATSAPP)
        .resourceType(SectoredResourceType.APPLICATION)
        .resourceId(applicationId)
        .build();
  }
}
