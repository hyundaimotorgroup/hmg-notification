package com.hmg.notification.integration.api.admin.model.communication.template.whatsapp;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateDto;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record UpdateWhatsAppTemplateRequest(
    @NotBlank(message = "[Request Body] {category} must be given")
    String category,
    WhatsAppTemplateStructure structure,
    @Length(max = 255)
    String label) {

  public UpdateWhatsAppTemplateDto toUpdateWhatsAppTemplateDto() {
    return UpdateWhatsAppTemplateDto.builder()
        .category(WhatsAppTemplateCategory.valueOf(category))
        .structure(structure)
        .label(label)
        .build();
  }

}
