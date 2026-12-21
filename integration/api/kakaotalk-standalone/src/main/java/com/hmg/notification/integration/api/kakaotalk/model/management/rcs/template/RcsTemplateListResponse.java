package com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template;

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