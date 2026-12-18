package com.hmg.notification.integration.api.admin.model.communication.template.rcs;

import java.util.List;
import lombok.Builder;

@Builder
public record RcsTemplateListResponse(
    List<RcsTemplateResponse> templates,
    Long totalCount,
    Boolean hasNext,
    Boolean hasPrevious
) {

}
