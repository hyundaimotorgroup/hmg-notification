package com.hmg.notification.base.domain.admin.applications.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.Set;
import lombok.Builder;

@Builder
public record UpdateApplicationMetaDto(
    String name,
    String description,
    ApplicationRegion region,
    Set<String> sectors,
    VendorPayerResult vendorPayer,
    VendorRegion vendorRegion) {

}
