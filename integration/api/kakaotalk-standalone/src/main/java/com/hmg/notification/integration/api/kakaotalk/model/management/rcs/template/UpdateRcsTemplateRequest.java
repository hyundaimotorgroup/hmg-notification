package com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template;

import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record UpdateRcsTemplateRequest(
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

  public UpdateRcsTemplateDto toUpdateRcsTemplateDto() {
    return UpdateRcsTemplateDto.of(name, label, description, content);
  }
}