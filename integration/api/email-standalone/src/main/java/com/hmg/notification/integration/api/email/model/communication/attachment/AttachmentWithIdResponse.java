package com.hmg.notification.integration.api.email.model.communication.attachment;

import lombok.Builder;

@Builder
public record AttachmentWithIdResponse(Integer attachmentId, String filename, Long size) {

}
