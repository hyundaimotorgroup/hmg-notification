package com.hmg.notification.base.common.ticket.ticket.sms;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordEntryTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    UUID originalRecordId) implements RecordEntryTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.SMS_RECORD_ENTRY;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public RecordEntryDLQTicket toStep1DLQTicket() {
    return new SmsRecordEntryStep1DLQTicket(productId, applicationId, recordEntryId, templateId, publishedAt, requestClosedAt, submitClosedAt, scheduledAt, null, 0L);
  }
}
