package com.hmg.notification.base.domain.sms.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateSmsTemplateEntryMetaDto(
    UUID productId, UUID entryId, String name, String description) {

}
