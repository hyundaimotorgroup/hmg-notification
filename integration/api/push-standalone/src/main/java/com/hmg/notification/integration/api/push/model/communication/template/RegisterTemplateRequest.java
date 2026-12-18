package com.hmg.notification.integration.api.push.model.communication.template;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @Length(max = 7, message = "[Request Body] length of {locale} must be smaller than 7") @NotBlank(message = "[Request Body] {defaultLocale} must be given") String defaultLocale,
    Set<@NotBlank(message = "[Request Body] element of {tags} must be given") String> tags,
    Boolean isBasicMode,
    @NotEmpty(message = "[Request Body] {localizedPayloads} must have at least one element") Map<@NotBlank(message = "[Request Body] key of {localizedPayloads} dictionary must be given") String, @NotNull(message = "[Request Body] value of {localizedPayloads} dictionary must be given") TemplatePayloadCommunicate> localizedPayloads) {

}
