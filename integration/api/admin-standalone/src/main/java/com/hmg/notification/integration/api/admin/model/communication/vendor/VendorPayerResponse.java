package com.hmg.notification.integration.api.admin.model.communication.vendor;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.util.List;

public record VendorPayerResponse(
    Long payerId,
    String payerName,
    VendorType  vendorType,
    String vendorId,
    List<NotificationType> notificationTypes,
    List<ApplicationRegion> regions,
    List<VendorRegion> vendorRegions) {

}
