package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordEntryTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime submitClosedAt) implements RecordEntryTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.EMAIL_RECORD_ENTRY;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public RecordEntryDLQTicket toStep1DLQTicket() {
    return  new EmailRecordEntryStep1DLQTicket(productId, applicationId, recordEntryId, templateId, publishedAt, requestClosedAt, submitClosedAt, scheduledAt, 0L);
  }
}
