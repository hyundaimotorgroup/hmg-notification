package com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record RegisterKakaotalkApplicationRequest(
    @Uuid(message = "[Request Body] {productId} must be UUID")
    @NotBlank(message = "[Request Body] {productId} must be given")
    String productId,
    Long payerId,
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @Enum(message = "[Request Body] {region} must be one of { KR, EU, NA }", clazz = ApplicationRegion.class)
    @NotBlank(message = "[Request Body] {region} must be given") String region,
    @Enum(message = "[Request Body] {vendorRegion} must be one of allowed vendor region", clazz = VendorRegion.class)
    @NotBlank(message = "[Request Body] {vendorRegion} must be given") String vendorRegion,
    @NotBlank(message = "[Request Body] {channelId} must be given")
    String channelId,
    @NotBlank(message = "[Request Body] {adminPhoneNumber} must be given")
    String adminPhoneNumber,
    @NotBlank(message = "[Request Body] {categoryCode} must be given")
    String categoryCode,
    Set<String> sectors) {

}
