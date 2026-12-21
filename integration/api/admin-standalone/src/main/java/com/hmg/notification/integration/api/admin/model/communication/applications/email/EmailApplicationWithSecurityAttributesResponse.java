package com.hmg.notification.integration.api.admin.model.communication.applications.email;

import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyResponse;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record EmailApplicationWithSecurityAttributesResponse(
    String productId,
    String applicationId,
    VendorPayerResponse vendorPayer,
    String name,
    ApplicationRegion region,
    VendorRegion vendorRegion,
    List<ApiKeyResponse> apiKeys,
    String description,
    String fromEmail,
    String fromName,
    Boolean isDomainOnly,
    EmailSecurityAttributesResponse securityAttributes,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
