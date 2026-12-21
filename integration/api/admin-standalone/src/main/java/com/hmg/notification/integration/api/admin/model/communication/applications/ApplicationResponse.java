package com.hmg.notification.integration.api.admin.model.communication.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record ApplicationResponse(
    String productId,
    String applicationId,
    VendorPayerResponse vendorPayer,
    String name,
    String description,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
