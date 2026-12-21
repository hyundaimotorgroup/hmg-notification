package com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryDLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.With;

public record KakaotalkRecordEntryStep1DLQTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    @With Long retryCount) implements RecordEntryDLQTicket {

  private static final RecordEntryTicketTopic TOPIC = RecordEntryTicketTopic.KAKAOTALK_RECORD_ENTRY;

  @Override
  public String getTopic() {
    return TOPIC.getStep1DLQTopic();
  }

  public KakaotalkRecordEntryStep1DLQTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }
}
