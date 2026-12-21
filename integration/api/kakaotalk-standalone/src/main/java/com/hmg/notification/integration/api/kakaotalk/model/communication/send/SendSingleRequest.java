package com.hmg.notification.integration.api.kakaotalk.model.communication.send;

import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.Map;

public record SendSingleRequest(
    @Pattern(
        regexp = "^((\\+[0-9][0-9])|0)[0-9]{10}$",
        message =
            "[Request Body] {receiverNumber} must be satisfy following regular expression: ^((\\+[0-9][0-9])|0)[0-9]{10}$")
    @NotNull(message = "[Request Body] {receiverNumber} must be given")
    String receiverNumber,
    @ByteSize(message = "[Request Body] byte size of {billingKey} must be less than 50 bytes", value = 50)
    @Pattern(regexp = "^[a-z0-9_-]+$", message = "[Request Body] {billingKey} only allowed lowercase letter, -, _ and numbers")
    String billingKey,
    Map<
        @NotBlank(message = "[Request Body] key of {parameters} must be given") String,
        @NotNull(message = "[Request Body] value of {parameters} must be given") String>
        parameters) {

}
