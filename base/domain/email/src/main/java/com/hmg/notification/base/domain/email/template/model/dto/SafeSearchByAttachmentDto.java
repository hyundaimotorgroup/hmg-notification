package com.hmg.notification.base.domain.email.template.model.dto;

import java.util.UUID;
import lombok.Builder;

@Builder
public record SafeSearchByAttachmentDto(UUID applicationId, Integer attachmentId) {

}
