package com.hmg.notification.integration.api.admin.model.communication.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.integration.api.admin.model.communication.applications.push.PushPlatformApplicationApnsRequest;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterApplicationRequest(
    @Uuid(message = "[Request Body] {productId} must be UUID")
    @NotBlank(message = "[Request Body] {productId} must be given")
    String productId,
    Long payerId,
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @Enum(message = "[Request Body] {region} must be one of { KR, EU, NA }", clazz = ApplicationRegion.class)
    @NotBlank(message = "[Request Body] {region] must be given") String region,
    @Enum(message = "[Request Body] {region} must be one of allowed vendor region", clazz = VendorRegion.class)
    @NotBlank(message = "[Request Body] {region} must be given") String vendorRegion,
    PushPlatformApplicationApnsRequest apns,
    Set<String> sectors) {

}
