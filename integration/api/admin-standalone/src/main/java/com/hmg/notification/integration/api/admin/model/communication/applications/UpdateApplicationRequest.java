package com.hmg.notification.integration.api.admin.model.communication.applications;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import java.util.Set;
import lombok.Builder;

@Builder
public record UpdateApplicationRequest(
    String name,
    String description,
    @Enum(message = "[Request Body] {region} must be one of { KR, EU, NA }", clazz = ApplicationRegion.class)
    String region,
    Boolean isDomainOnly,
    Set<String> sectors,
    Long payerId,
    @Enum(message = "[Request Body] {vendorRegion} must be one of @VendorRegion", clazz = VendorRegion.class, setDefaultValue = true)
    String vendorRegion) {

}
