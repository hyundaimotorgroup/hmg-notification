package com.hmg.notification.base.common.ticket.ticket.push;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String deviceId,
    String alias,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordTicket, TemplateSendRequest {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public PushRecordStep1DLQTicket toStep1DLQTicket() {
    return new PushRecordStep1DLQTicket(
        productId,
        applicationId,
        recordEntryId,
        collectorId,
        recordSequence,
        deviceId,
        alias,
        parameters,
        requestedAt,
        0L
    );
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
