package com.hmg.notification.base.common.ticket.ticket.sms.dlq;

import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.With;

public record SmsRecordEntryStep1DLQTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    UUID originalRecordId,
    @With Long retryCount) implements RecordEntryDLQTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.SMS_RECORD_ENTRY;

  @Override
  public String getTopic() {
    return TOPIC.getStep1DLQTopic();
  }

  public SmsRecordEntryStep1DLQTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }
}
