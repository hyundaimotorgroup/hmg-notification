package com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record WhatsAppSenderResponse(
    String productId,
    String applicationId,
    VendorPayerResponse vendorPayer,
    String name,
    ApplicationRegion region,
    VendorRegion vendorRegion,
    String description,
    Long businessAccountId,
    String senderNumber,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
