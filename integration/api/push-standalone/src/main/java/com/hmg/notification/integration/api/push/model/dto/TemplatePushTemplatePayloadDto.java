package com.hmg.notification.integration.api.push.model.dto;

import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayload;
import java.util.UUID;
import lombok.Builder;

@Builder
public record TemplatePushTemplatePayloadDto(
    UUID applicationId,
    UUID productId,
    UUID entryId,
    Integer payloadId,
    String locale,
    String apnsPayload,
    String gcmPayload,
    String defaultPayload)
    implements PushTemplatePayload {

}
