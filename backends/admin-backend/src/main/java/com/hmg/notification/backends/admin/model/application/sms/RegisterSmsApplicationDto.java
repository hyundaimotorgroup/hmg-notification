package com.hmg.notification.backends.admin.model.application.sms;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.RegisterSmsApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterSmsApplicationDto(
    UUID productId,
    VendorPayerResult vendorPayer,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    PhaseType phase,
    String name,
    String description,
    String senderNumber,
    String awsResourceName,
    Boolean internationalSendingEnabled,
    SmsTargetType smsTargetType,
    SmsTargetPropertyType smsTargetPropertyType,
    Set<String> sectors
) implements RegisterSmsApplication {

  public CreateApplication toCreateApplication() {
    return CreateApplicationDto.builder()
        .productId(productId)
        .applicationRegion(applicationRegion)
        .vendorPayer(vendorPayer)
        .vendorRegion(vendorRegion)
        .name(name)
        .description(description)
        .phase(phase)
        .vendorPayer(vendorPayer)
        .build();
  }

}
