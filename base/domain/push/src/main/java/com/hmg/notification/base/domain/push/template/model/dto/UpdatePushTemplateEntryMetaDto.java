package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdatePushTemplateEntryMetaDto(
    UUID entryId,
    UUID applicationId,
    String locale,
    String name,
    String description,
    String defaultLocale,
    Boolean isBasicMode,
    Set<String> tags) {

}
