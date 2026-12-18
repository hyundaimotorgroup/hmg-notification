package com.hmg.notification.base.common.ticket.ticket.email.dlq;

import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailRecordStep2DLQTicket<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    ENTITY entitySnapshot,
    @With Long retryCount) implements RecordDLQTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.EMAIL_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep2DLQTopic();
  }

  public EmailRecordStep2DLQTicket<ENTITY> withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }
}
