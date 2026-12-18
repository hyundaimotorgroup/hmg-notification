package com.hmg.notification.integration.api.sms.model.communication.send;

import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.Map;

public record SendSingleRequest(
    @NotNull(message = "[Request Body] {receiverNumber} must be given")
    String receiverNumber,
    String senderNumber,
    MessageSizeLimitPolicy messageSizeLimitPolicy,
    @ByteSize(message = "[Request Body] byte size of {billingKey} must be less than 50 bytes", value = 50)
    @Pattern(regexp = "^[a-z0-9_-]+$", message = "[Request Body] {billingKey} only allowed lowercase letter, -, _ and numbers")
    @Schema(example = "null")
    String billingKey,
    Map<
        @NotBlank(message = "[Request Body] key of {parameters} must be given") String,
        @NotNull(message = "[Request Body] value of {parameters} must be given") String>
        parameters) {

}
