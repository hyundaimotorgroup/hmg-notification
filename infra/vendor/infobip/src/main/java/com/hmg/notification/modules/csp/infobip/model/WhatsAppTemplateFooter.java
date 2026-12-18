package com.hmg.notification.modules.csp.infobip.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record WhatsAppTemplateFooter(
    @Length(max = 60, message = "[Request Body] length of {footer.text} must be smaller than 30")
    String text,
    Integer codeExpirationMinutes
) {

}
