package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailRecordEntryResendTicket(
    UUID productId,
    UUID applicationId,
    UUID originalRecordEntryId,
    UUID newRecordEntryId,
    ZonedDateTime publishedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime requestClosedAt,
    Boolean includeUndeliveredRecipients,
    Boolean dryRun,
    @With Long retryCount
) implements RecordEntryResendTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.EMAIL_RECORD_ENTRY_RESEND;

  @Override
  public String getTopic(DlqStepType dlqStepType) {
    return TOPIC.getTopic(dlqStepType);
  }

  public EmailRecordEntryResendTicket withIncreasedRetryCount() {
    return withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
