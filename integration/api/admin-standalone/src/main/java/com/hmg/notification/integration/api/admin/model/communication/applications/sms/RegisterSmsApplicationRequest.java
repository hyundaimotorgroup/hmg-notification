package com.hmg.notification.integration.api.admin.model.communication.applications.sms;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterSmsApplicationRequest(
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
    String senderNumber,
    String awsResourceName,
    Boolean internationalSendingEnabled,
    SmsTargetType smsTargetType,
    SmsTargetPropertyType smsTargetPropertyType,
    Set<String> sectors) {

}
