package com.hmg.notification.integration.api.admin.model.communication.applications.rcs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record RcsApplicationResponse(
    String productId,
    String applicationId,
    String name,
    String description,
    ApplicationRegion region,
    VendorRegion vendorRegion,
    List<ApiKeyResponse> apiKeys,
    String sender,
    String brand,
    RcsSenderUseCase useCase,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}
