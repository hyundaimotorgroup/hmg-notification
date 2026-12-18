package com.hmg.notification.base.domain.sms.template.model.dto;

import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByTemplateEntryIdsDto(UUID productId, List<UUID> entryIds) {

}
