package com.hmg.notification.integration.api.sms.model.communication.attachment;

import lombok.Builder;

@Builder
public record AttachmentWithIdResponse(Integer attachmentId, String filename, Long size) {

}
