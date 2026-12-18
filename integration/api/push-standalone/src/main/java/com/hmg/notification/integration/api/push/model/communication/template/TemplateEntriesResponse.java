package com.hmg.notification.integration.api.push.model.communication.template;

import java.util.List;
import lombok.Builder;

@Builder
public record TemplateEntriesResponse(
    List<TemplateEntryResponse> results,
    Boolean hasNext,
    Boolean hasPrevious) {

}
