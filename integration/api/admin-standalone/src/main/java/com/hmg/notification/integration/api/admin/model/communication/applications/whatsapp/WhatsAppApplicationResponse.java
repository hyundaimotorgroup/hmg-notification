package com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record WhatsAppApplicationResponse(
    String productId,
    String applicationId,
    VendorPayerResponse vendorPayer,
    String name,
    ApplicationRegion region,
    VendorRegion vendorRegion,
    List<ApiKeyResponse> apiKeys,
    String description,
    Long businessAccountId,
    String sender,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
