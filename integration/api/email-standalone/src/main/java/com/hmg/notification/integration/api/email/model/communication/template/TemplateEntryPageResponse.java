package com.hmg.notification.integration.api.email.model.communication.template;

import java.util.List;
import lombok.Builder;

@Builder
public record TemplateEntryPageResponse(
    List<TemplateEntryResponse> results, Integer page, Integer size, Long totalItems) {

}
