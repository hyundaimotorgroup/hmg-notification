package com.hmg.notification.backends.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.UpdateApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateApplicationMock(
    UUID applicationId,
    String name,
    String description,
    ApplicationRegion region,
    VendorPayerResult vendorPayer,
    VendorRegion vendorRegion)
    implements UpdateApplication {

}
