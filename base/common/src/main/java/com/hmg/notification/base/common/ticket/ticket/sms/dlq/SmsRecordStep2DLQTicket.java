package com.hmg.notification.base.common.ticket.ticket.sms.dlq;

import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record SmsRecordStep2DLQTicket<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    ENTITY entitySnapshot,
    @With Long retryCount) implements RecordDLQTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.SMS_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep2DLQTopic();
  }

  public SmsRecordStep2DLQTicket<ENTITY> withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }
}
