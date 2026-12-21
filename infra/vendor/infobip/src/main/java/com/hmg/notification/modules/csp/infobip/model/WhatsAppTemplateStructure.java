package com.hmg.notification.modules.csp.infobip.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WhatsAppTemplateStructure(
    WhatsAppTemplateHeader header,
    WhatsAppTemplateBody body,
    WhatsAppTemplateFooter footer,
    List<WhatsAppTemplateButton> buttons,
    WhatsAppTemplateCarousel carousel
) {

}
