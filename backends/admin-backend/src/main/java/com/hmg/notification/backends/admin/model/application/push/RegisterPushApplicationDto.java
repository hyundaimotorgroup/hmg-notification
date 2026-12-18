package com.hmg.notification.backends.admin.model.application.push;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.push.RegisterPushApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationApns;
import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationGcm;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterPushApplicationDto(
    UUID productId,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    PhaseType phase,
    String name,
    String description,
    UpdatePushPlatformApplicationApns apns,
    UpdatePushPlatformApplicationGcm gcm,
    VendorPayerResult vendorPayer,
    Set<String> sectors) implements RegisterPushApplication {

  public CreateApplication toCreateApplication() {
    return CreateApplicationDto.builder()
        .productId(productId)
        .applicationRegion(applicationRegion)
        .vendorRegion(vendorRegion)
        .phase(phase)
        .name(name)
        .description(description)
        .vendorPayer(vendorPayer)
        .build();
  }

}
