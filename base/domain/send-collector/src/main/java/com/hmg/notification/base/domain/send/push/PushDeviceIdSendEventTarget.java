package com.hmg.notification.base.domain.send.push;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushDeviceIdRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushDeviceIdRecordTicket;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushDeviceIdSendEventTarget(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String deviceId,
    String type,
    Map<String, String> parameters,
    ZonedDateTime requestedAt
) implements SendEventTarget {

  @Override
  public RecordTicket toRecordTicket() {
    return PushDeviceIdRecordTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .deviceId(deviceId)
        .type(type)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }

  @Override
  public RecordMetadata toRecordMetadata() {
    return PushDeviceIdRecordMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .deviceId(deviceId)
        .type(type)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
