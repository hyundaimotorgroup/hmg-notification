package com.hmg.notification.integration.api.admin.model.communication.billing;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record BillingKeySearchRequest(
    @RequestParam(name = "billingKey", required = false) String billingKey,
    @RequestParam(name = "deleted", required = false) Boolean deleted,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) {

}
