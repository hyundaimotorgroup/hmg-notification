package com.hmg.notification.integration.api.push.model.communication.template;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record TemplateSearchRequest(
    @RequestParam(required = false) @Uuid(message = "[Query parameter] {templateId} must be UUID") String templateId,
    @RequestParam(required = false) String templateName,
    @RequestParam(required = false) String locale,
    @RequestParam Integer page,
    @RequestParam Integer size
) {

}
