package com.hmg.notification.base.domain.send.kakaotalk;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.kakaotalk.KakaotalkRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.KakaotalkRecordTicket;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkSendEventTarget(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    Map<String, String> parameters,
    ZonedDateTime requestedAt
) implements SendEventTarget {

  @Override
  public RecordTicket toRecordTicket() {
    return KakaotalkRecordTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .billingKey(billingKey)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }

  @Override
  public RecordMetadata toRecordMetadata() {
    return KakaotalkRecordMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
