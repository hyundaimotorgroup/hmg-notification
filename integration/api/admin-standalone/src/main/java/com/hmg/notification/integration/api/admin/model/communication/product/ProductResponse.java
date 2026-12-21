package com.hmg.notification.integration.api.admin.model.communication.product;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ProductResponse(
    UUID productId,
    String name,
    String description,
    String phase,
    String corpNo,
    String gmdmCode,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
