package com.hmg.notification.integration.api.admin.model.communication.template.rcs;

import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterRcsTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given")
    String name,
    @Length(max = 255, message = "[Request Body] {label} of locale must be smaller than 255")
    String label,
    @Length(max = 255, message = "[Request Body] {description} of locale must be smaller than 255")
    String description,
    @Valid
    @NotNull(message = "[Request Body] {content} must be given")
    RcsContent content
) {

  public CreateRcsTemplateDto toCreateRcsTemplateDto() {
    return CreateRcsTemplateDto.of(name, label, description, content);
  }
}
