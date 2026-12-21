package com.hmg.notification.integration.api.admin.model.communication.vendor;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.util.List;

public record VendorPayerRequest(
    String payerName,
    List<NotificationType> notificationTypes,
    VendorType vendorType,
    String vendorId,
    List<ApplicationRegion> applicationRegions,
    List<VendorRegion> vendorRegions) {

}
