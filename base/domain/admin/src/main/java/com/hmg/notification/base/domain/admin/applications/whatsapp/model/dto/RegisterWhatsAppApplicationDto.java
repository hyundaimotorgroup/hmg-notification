package com.hmg.notification.base.domain.admin.applications.whatsapp.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.RegisterWhatsAppApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterWhatsAppApplicationDto(
    UUID productId,
    VendorPayerResult vendorPayer,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    PhaseType phase,
    String name,
    String description,
    String sender,
    Long businessAccountId,
    Set<String> sectors
) implements RegisterWhatsAppApplication {

  public CreateApplication toCreateApplication() {
    return CreateApplicationDto.builder()
        .productId(productId)
        .applicationRegion(applicationRegion)
        .vendorRegion(vendorRegion)
        .name(name)
        .description(description)
        .phase(phase)
        .vendorPayer(vendorPayer)
        .build();
  }

}
