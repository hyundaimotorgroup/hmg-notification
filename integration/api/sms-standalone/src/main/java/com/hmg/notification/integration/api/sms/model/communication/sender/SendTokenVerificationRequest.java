package com.hmg.notification.integration.api.sms.model.communication.sender;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record SendTokenVerificationRequest(@NotBlank String phoneNumber,
                                           @NotBlank String billingKey) {

}