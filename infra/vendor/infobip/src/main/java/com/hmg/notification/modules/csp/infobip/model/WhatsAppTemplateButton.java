package com.hmg.notification.modules.csp.infobip.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateButtonType;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record WhatsAppTemplateButton(
    WhatsAppTemplateButtonType type,
    @Length(max = 25, message = "[Request Body] length of {button.text} must be smaller than 25")
    String text,
    String phoneNumber,
    String url,
    String example,
    Long flowId,
    String flowAction,
    String navigateScreen,
    String variant,
    String otpType,
    String autofillText,
    String packageName,
    String signatureHash
) {

}
