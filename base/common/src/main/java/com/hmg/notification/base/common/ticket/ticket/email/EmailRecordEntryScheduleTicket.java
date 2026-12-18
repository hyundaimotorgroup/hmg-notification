package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailRecordEntryScheduleTicket(
    UUID recordEntryId,
    UUID productId,
    UUID applicationId,
    String templateId,
    ZonedDateTime scheduledAt,
    @With Long retryCount) implements RecordEntryScheduleTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.EMAIL_RECORD_ENTRY_SCHEDULE;

  @Override
  public String getTopic(final DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public EmailRecordEntryScheduleTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
