package com.hmg.notification.base.domain.admin.payer.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.List;

public record VendorPayerDetailDto(
    Long payerId,
    String payerName,
    VendorType vendorType,
    List<NotificationType> notificationTypes,
    String vendorId,
    List<ApplicationRegion> applicationRegions,
    List<VendorRegion> vendorRegions
) implements VendorPayerResult {

}
