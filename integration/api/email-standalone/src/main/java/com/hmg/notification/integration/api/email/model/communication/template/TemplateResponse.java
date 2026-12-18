package com.hmg.notification.integration.api.email.model.communication.template;

import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import lombok.Builder;

@Builder
public record TemplateResponse(
    String templateId,
    String name,
    String description,
    String subject,
    String text,
    String html,
    String deliveryType,
    List<AttachmentWithIdResponse> attachments,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) {

}
