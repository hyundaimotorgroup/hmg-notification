package com.hmg.notification.base.domain.sms.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchTemplatePayloadDto(UUID productId, UUID entryId) {

}
