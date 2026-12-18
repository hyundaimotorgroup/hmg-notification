package com.hmg.notification.base.common.ticket.ticket.push.dlq;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record PushRecordStep1DLQTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String deviceId,
    String alias,
    Map<String, String> parameters,
    ZonedDateTime requestedAt,
    @With Long retryCount) implements RecordDLQTicket, TemplateSendRequest{

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep1DLQTopic();
  }

  public PushRecordStep1DLQTicket withIncreasedRetryTicket() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }

  public <ENTITY> PushRecordStep2DLQTicket<ENTITY> toStep2DLQTicket(ENTITY entity) {
    return new PushRecordStep2DLQTicket<>(
        productId(),
        applicationId(),
        recordEntryId(),
        collectorId(),
        recordSequence(),
        entity,
        0L
    );
  }
}
