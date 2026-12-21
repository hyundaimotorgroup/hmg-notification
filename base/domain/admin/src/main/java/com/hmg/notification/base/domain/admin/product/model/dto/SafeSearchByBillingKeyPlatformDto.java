package com.hmg.notification.base.domain.admin.product.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByBillingKeyPlatformDto(
    UUID productId,
    ZonedDateTime from,
    ZonedDateTime to,
    PageRequest pageRequest
) {

}
