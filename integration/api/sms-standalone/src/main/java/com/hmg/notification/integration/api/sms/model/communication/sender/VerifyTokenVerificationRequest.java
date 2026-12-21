package com.hmg.notification.integration.api.sms.model.communication.sender;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record VerifyTokenVerificationRequest(@NotBlank String phoneNumber,
                                             @NotBlank String token) {

}