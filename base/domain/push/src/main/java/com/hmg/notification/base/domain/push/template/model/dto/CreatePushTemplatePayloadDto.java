package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record CreatePushTemplatePayloadDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    String locale,
    String apnsPayload,
    String gcmPayload,
    String defaultPayload) {

}
