package com.hmg.notification.base.common.ticket.event;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface ResendEvent {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  ZonedDateTime publishedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime requestClosedAt();

  Boolean includeUndeliveredRecipients();

  Boolean dryRun();

  RecordEntryResendTicket toRecordEntryResendTicket();

}
