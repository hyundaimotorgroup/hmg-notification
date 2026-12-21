package com.hmg.notification.base.domain.admin.product.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.ProductStatusType;
import com.hmg.notification.base.common.dto.admin.model.product.ProductResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ProductDetailDto(
    UUID productId,
    String name,
    String description,
    PhaseType phase,
    ProductStatusType status,
    String corpNo,
    String gmdmCode,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements ProductResult {

}
