package com.hmg.notification.base.domain.admin.product.model.dto;

import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByBillingKeyDto(
    UUID productId,
    Boolean deleted,
    String billingKey,
    PageRequest pageRequest
    ) {

}
