package com.hmg.notification.base.domain.sms.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateSmsTemplateDto(UUID productId, String name, String description) {

}
