package com.hmg.notification.base.domain.send.sms;

import com.hmg.notification.base.common.ticket.event.ResendEvent;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryResendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsResendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    ZonedDateTime publishedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime requestClosedAt,
    String billingKey,
    Boolean includeUndeliveredRecipients,
    Boolean dryRun) implements ResendEvent {

  public RecordEntryResendTicket toRecordEntryResendTicket() {
    return SmsRecordEntryResendTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .originalRecordEntryId(recordEntryId)
        .newRecordEntryId(UUID.randomUUID())
        .publishedAt(publishedAt)
        .submitClosedAt(submitClosedAt)
        .requestClosedAt(requestClosedAt)
        .billingKey(billingKey)
        .includeUndeliveredRecipients(includeUndeliveredRecipients)
        .dryRun(dryRun)
        .build();
  }

}
