package com.hmg.notification.integration.api.push.model.communication.template;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record UpdateTemplatePayloadRequest(
    Boolean isBasicMode,
    @Length(max = 7, message = "[Request Body] length of {locale} must be smaller than 7")
    @NotBlank(message = "[Request Body] {locale} must be given") String locale,
    @NotNull(message = "[Request Body] {payload} must be given")
    TemplatePayloadCommunicate payload) {

}
