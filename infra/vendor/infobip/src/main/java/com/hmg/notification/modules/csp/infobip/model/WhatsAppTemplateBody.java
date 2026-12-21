package com.hmg.notification.modules.csp.infobip.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record WhatsAppTemplateBody(
    String text,
    List<String> examples,
    Boolean addSecurityRecommendation
) {

}
