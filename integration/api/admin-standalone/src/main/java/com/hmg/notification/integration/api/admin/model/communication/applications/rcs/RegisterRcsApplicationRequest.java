package com.hmg.notification.integration.api.admin.model.communication.applications.rcs;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterRcsApplicationRequest(
    @Uuid(message = "[Request Body] {productId} must be UUID")
    @NotBlank(message = "[Request Body] {productId} must be given")
    String productId,
    Long payerId,
    @NotBlank(message = "[Request Body] {name} must be given")
    String name,
    String description,
    @Enum(message = "[Request Body] {region} must be on of { KR, EU, NA }", clazz = ApplicationRegion.class)
    @NotBlank(message = "[Request Body] {region} must be given")
    String region,
    @Enum(message = "[Request Body] {vendorRegion} must be one of allowed vendor region", clazz = VendorRegion.class)
    @NotBlank(message = "[Request Body] {vendorRegion} must be given")
    String vendorRegion,
    String sender,
    String brand,
    @Enum(message = "[Request Body] {useCase} must be on of { OTP, TRANSACTIONAL, PROMOTIONAL, MULTI_USE }", clazz = RcsSenderUseCase.class)
    @NotBlank(message = "[Request Body] {useCase} must be given")
    String useCase,
    @NotBlank(message = "[Request Body] {credentialKey} must be given")
    String credentialKey, // sender
    Set<String> sectors
) {

}
