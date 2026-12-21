package com.hmg.notification.integration.api.push.model.communication.template;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import org.springframework.validation.annotation.Validated;

@Validated
public record UpdateTemplateMetaRequest(
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    Set<@NotBlank(message = "[Request Body] element of {tags} must be given") String> tags,
    @NotBlank(message = "[Request Body] {defaultLocale} must be given") String defaultLocale,
    Boolean isBasicMode) {

}
