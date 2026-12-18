package com.hmg.notification.modules.csp.infobip.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateHeaderFormat;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record WhatsAppTemplateHeader(
    WhatsAppTemplateHeaderFormat format,
    @Length(max = 60, message = "[Request Body] length of {header.text} must be smaller than 60")
    String text,
    String example
) {

}
