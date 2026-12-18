package com.hmg.notification.integration.api.admin.model.communication.billing;

import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterBillingKeyRequest(
    // TODO: Billing key 영어, 숫자, 언더바 검사
    @NotBlank(message = "[Request Body] {billingKey} must be given")
    @ByteSize(message = "[Request Body] byte size of {billingKey} must be less than 50 bytes", value = 50)
    @Pattern(regexp = "^[a-z0-9_-]+$", message = "[Request Body] {billingKey} only allowed lowercase letter, -, _ and numbers")
    String billingKey,
    @ByteSize(message = "[Request Body] byte size of {description} must be less than 1,000 bytes", value = 1000)
    String description
) {
}
