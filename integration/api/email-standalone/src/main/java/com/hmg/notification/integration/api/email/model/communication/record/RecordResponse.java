package com.hmg.notification.integration.api.email.model.communication.record;

import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.base.common.api.response.SingleResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record RecordResponse(
    String recordId,
    Integer recordNumber,
    String senderEmail,
    String senderName,
    String receiverEmail,
    String receiverName,
    String subject,
    String text,
    String html,
    String status,
    String eventType,
    Long bulkRecordNumber,
    String primaryFailureType,
    String secondaryFailureType,
    List<AttachmentWithIdResponse> attachments,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime openedAt,
    ZonedDateTime failedAt,
    String resultCode,
    String failedReason) implements SingleResponse<RecordResponse> {

  @Override
  public RecordResponse item() {
    return this;
  }

}
