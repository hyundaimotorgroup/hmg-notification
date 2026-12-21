package com.hmg.notification.integration.api.admin.model.communication.product;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterProductRequest(
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @Enum(
        clazz = PhaseType.class,
        message = "[Request Body] {phase} must be one of DEV, STG, PROD with case insensitive")
    @NotBlank(message = "[Request Body] {phase} must be given")
    String phase,
    @NotBlank(message = "[Request Body] {corpNo} must be given")
    String corpNo,
    @NotBlank(message = "[Request Body] {gmdmCode} must be given")
    String gmdmCode) {

}
