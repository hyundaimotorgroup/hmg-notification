package com.hmg.notification.integration.api.email.model.communication.send;

import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record SyncSendSingleResponse(
    String recordId,
    String senderEmail,
    String senderName,
    String receiverEmail,
    String receiverName,
    String subject,
    String text,
    String html,
    String deliveryType,
    String status,
    String reason,
    List<AttachmentWithIdResponse> attachments,
    ZonedDateTime requestedAt) {

}
