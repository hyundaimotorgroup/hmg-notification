package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchTemplatePayloadDto(UUID applicationId, UUID entryId, UUID productId) {

}
