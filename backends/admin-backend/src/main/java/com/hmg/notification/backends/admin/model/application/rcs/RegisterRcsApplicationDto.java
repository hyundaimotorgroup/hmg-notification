package com.hmg.notification.backends.admin.model.application.rcs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RegisterRcsApplication;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterRcsApplicationDto(
     UUID productId,
     VendorPayerResult vendorPayer,
     ApplicationRegion applicationRegion,
     VendorRegion vendorRegion,
     String name,
     String description,
     String sender,
     String brand,
     RcsSenderUseCase useCase,
     PhaseType phase,
     Set<String> sectors
    ) implements RegisterRcsApplication {

  @Override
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
