package com.hmg.notification.integration.api.admin.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import java.util.List;

public record VendorPayerDto(
    String payerName,
    List<NotificationType> notificationTypes,
    VendorType vendorType,
    String vendorId,
    List<ApplicationRegion> applicationRegions,
    List<VendorRegion> vendorRegions
) implements VendorPayer {

}
