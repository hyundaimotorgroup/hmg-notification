package com.hmg.notification.base.domain.send.push;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordTicket;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushSendEventTarget(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String deviceId,
    String alias,
    Map<String, String> parameters,
    ZonedDateTime requestedAt
) implements SendEventTarget {

  @Override
  public RecordTicket toRecordTicket() {
    return PushRecordTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .deviceId(deviceId)
        .alias(alias)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }

  @Override
  public RecordMetadata toRecordMetadata() {
    return PushRecordMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .deviceId(deviceId)
        .alias(alias)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
