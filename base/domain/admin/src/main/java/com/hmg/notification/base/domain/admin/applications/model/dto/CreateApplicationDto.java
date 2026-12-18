package com.hmg.notification.base.domain.admin.applications.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateApplicationDto(
    UUID productId,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    String name,
    String description,
    PhaseType phase,
    VendorPayerResult vendorPayer) implements CreateApplication {

}
