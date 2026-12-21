package com.hmg.notification.backends.admin.model.application.email;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.email.RegisterEmailApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.email.UpdateEmailApplicationFrom;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterEmailApplicationDto(
    UUID productId,
    VendorPayerResult vendorPayer,
    String name,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    PhaseType phase,
    String description,
    String fromEmail,
    String fromName,
    String fromArn,
    Boolean isDomainOnly,
    Set<String> sectors
) implements RegisterEmailApplication {

  public CreateApplicationDto toCreateApplication() {
    return CreateApplicationDto.builder()
        .name(this.name())
        .applicationRegion(this.applicationRegion())
        .vendorRegion(this.vendorRegion())
        .description(this.description())
        .productId(this.productId())
        .vendorPayer(this.vendorPayer())
        .build();
  }

  public UpdateEmailApplicationFrom toUpdateFrom(final UUID applicationId) {
    return UpdateEmailApplicationFromDto.builder()
        .fromArn(fromArn)
        .fromEmail(fromEmail)
        .fromName(fromName)
        .build();
  }
}
