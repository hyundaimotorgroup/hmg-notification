package com.hmg.notification.integration.api.kakaotalk.model.management.rcs.sender;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record RcsSenderResponse(
    String productId,
    String applicationId,
    ApplicationRegion region,
    String name,
    String description,
    String senderNumber,
    String brand,
    RcsSenderUseCase useCase,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) {

}