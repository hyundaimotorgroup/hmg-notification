package com.hmg.notification.base.domain.email.template.model.dto;

import tools.jackson.databind.annotation.JsonDeserialize;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailTemplatePayloadDetailDto(
    UUID productId,
    UUID entryId,
    Integer payloadId,
    String subject,
    String text,
    String html,
    String locale,
    EmailDeliveryType deliveryType,
    Boolean confirmed,
    Boolean archived,
    @JsonDeserialize(contentAs = EmailPayloadAttachmentDetailDto.class)
    @With List<? extends EmailPayloadAttachment> attachments,
    @JsonDeserialize(contentAs = EmailPayloadAttachmentDetailDto.class)
    @With List<? extends EmailPayloadAttachment> contents,
    ZonedDateTime createdAt,
    String createdBy)
    implements EmailTemplatePayloadResult {
}
