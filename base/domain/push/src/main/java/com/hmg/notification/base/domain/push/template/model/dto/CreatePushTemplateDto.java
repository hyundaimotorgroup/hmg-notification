package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreatePushTemplateDto(
    UUID productId, UUID applicationId, String name, String description, String defaultLocale, Boolean isBasicMode, Set<String> tags) {

}
