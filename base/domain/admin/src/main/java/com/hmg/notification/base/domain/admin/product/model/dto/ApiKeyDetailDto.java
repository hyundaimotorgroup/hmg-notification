package com.hmg.notification.base.domain.admin.product.model.dto;

import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ApiKeyDetailDto(
    UUID apiKey,
    UUID productId,
    UUID applicationId,
    Boolean enabled,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements ApiKeyResult {

}
