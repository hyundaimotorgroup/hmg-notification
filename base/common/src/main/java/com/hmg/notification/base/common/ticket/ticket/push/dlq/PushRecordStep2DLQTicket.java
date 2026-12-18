package com.hmg.notification.base.common.ticket.ticket.push.dlq;

import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record PushRecordStep2DLQTicket<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    ENTITY entitySnapshot,
    @With Long retryCount) implements RecordDLQTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep2DLQTopic();
  }

  public PushRecordStep2DLQTicket<ENTITY> withIncreasedRetryTicket() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }
}
