package com.hmg.notification.base.domain.send.email;

import com.hmg.notification.base.common.ticket.event.ResendEvent;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryResendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailResendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    ZonedDateTime publishedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime requestClosedAt,
    Boolean includeUndeliveredRecipients,
    Boolean dryRun
) implements ResendEvent {

  @Override
  public RecordEntryResendTicket toRecordEntryResendTicket() {
    return EmailRecordEntryResendTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .originalRecordEntryId(recordEntryId)
        .newRecordEntryId(UUID.randomUUID())
        .publishedAt(publishedAt)
        .submitClosedAt(submitClosedAt)
        .requestClosedAt(requestClosedAt)
        .includeUndeliveredRecipients(includeUndeliveredRecipients)
        .dryRun(dryRun)
        .build();
  }
}
