package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.List;
import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchTemplateEntryIdsDto(UUID productId, List<UUID> entryIds) {

}
