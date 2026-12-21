package com.hmg.notification.base.domain.send.email;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordTicket;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailSendEventTarget(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String email,
    String name,
    Map<String, String> parameters,
    ZonedDateTime requestedAt
) implements SendEventTarget {

  @Override
  public RecordTicket toRecordTicket() {
    return EmailRecordTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .email(email)
        .name(name)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }

  @Override
  public RecordMetadata toRecordMetadata() {
    return EmailRecordMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .email(email)
        .name(name)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
