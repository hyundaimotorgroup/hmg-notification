package com.hmg.notification.base.domain.admin.applications.push.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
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
public record PushApplicationDetailDto(
    UUID productId,
    UUID applicationId,
    String name,
    String description,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    String apnsSandboxPrincipal,
    String apnsSandboxCredential,
    String apnsPrincipal,
    String apnsCredential,
    String apnsAwsPlatformApplicationArn,
    String gcmCredential,
    String gcmAwsPlatformApplicationArn,
    Boolean apnsSandbox,
    Boolean enabled,
    Set<String> sectors,
    VendorPayerDetailDto vendorPayer,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements PushApplicationResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.PUSH)
        .resourceType(SectoredResourceType.APPLICATION)
        .resourceId(applicationId)
        .build();
  }
}
