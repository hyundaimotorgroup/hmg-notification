package com.hmg.notification.integration.api.admin.model.communication.template.whatsapp;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.CreateWhatsAppTemplateDto;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterWhatsAppTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given")
    String name,

    @NotBlank(message = "[Request Body] {language} must be given")
    String language,

    @NotBlank(message = "[Request Body] {category} must be given")
    String category,

    @NotNull(message = "[Request Body] {structure} must be given")
    WhatsAppTemplateStructure structure,

    @Length(max = 255)
    String label,

    @Length(max = 255)
    String description) {

  public CreateWhatsAppTemplateDto toCreateWhatsAppTemplateDto() {
    return CreateWhatsAppTemplateDto.builder()
        .name(name)
        .language(WhatsAppTemplateLanguage.fromCode(language))
        .category(WhatsAppTemplateCategory.valueOf(category))
        .structure(structure)
        .label(label)
        .description(description)
        .build();
  }

}
