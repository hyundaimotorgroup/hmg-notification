package com.hmg.notification.backends.sms.model.nhn;

import lombok.Builder;

@Builder
public record UploadAttachmentRequest(
    String fileName,
    String fileBody,
    String createUser
) {

}
