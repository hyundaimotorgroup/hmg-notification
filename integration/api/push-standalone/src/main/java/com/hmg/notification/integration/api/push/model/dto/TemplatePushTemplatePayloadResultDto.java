package com.hmg.notification.integration.api.push.model.dto;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayloadResult;
import java.time.ZonedDateTime;
import java.util.UUID;

public record TemplatePushTemplatePayloadResultDto(
    UUID productId,
    UUID entryId,
    Integer payloadId,
    String locale,
    String apnsPayload,
    String gcmPayload,
    String defaultPayload,
    ZonedDateTime createdAt,
    String createdBy)
    implements PushTemplatePayloadResult, Creatable {

}
