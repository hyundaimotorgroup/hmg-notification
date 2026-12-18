package com.hmg.notification.base.common.ticket.ticket.push;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordEntryTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime scheduledAt,
    ZonedDateTime submitClosedAt) implements RecordEntryTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.PUSH_RECORD_ENTRY;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public RecordEntryDLQTicket toStep1DLQTicket() {
    return new PushRecordEntryStep1DLQTicket(productId, applicationId, recordEntryId, templateId,
        publishedAt, requestClosedAt, submitClosedAt, scheduledAt, 0L);
  }
}
