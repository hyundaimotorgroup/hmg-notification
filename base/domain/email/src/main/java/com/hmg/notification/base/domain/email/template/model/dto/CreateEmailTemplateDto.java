package com.hmg.notification.base.domain.email.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateEmailTemplateDto(UUID productId, String name, String description) {

}
