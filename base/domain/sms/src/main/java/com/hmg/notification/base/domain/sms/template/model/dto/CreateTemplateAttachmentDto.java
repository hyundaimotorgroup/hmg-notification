package com.hmg.notification.base.domain.sms.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateTemplateAttachmentDto(
    UUID productId,
    String filename,
    Long size,
    String s3Location,
    String cspAttachmentId) {

}
