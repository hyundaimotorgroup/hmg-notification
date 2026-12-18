package com.hmg.notification.integration.api.admin.model.communication.billing;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record BillingKeyPlatformSearchRequest(
    @RequestParam(name = "fromDate") @NotNull(message = "[Query Parameter] {fromDate} must be given") ZonedDateTime fromDate,
    @RequestParam(name = "productId", required = false) @Uuid(message = "[Query Parameter] {productId} must be UUID") String productId,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) {
}
