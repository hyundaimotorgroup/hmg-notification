package com.hmg.notification.base.common.ticket.ticket;

import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordEntryResendTicket extends ResendTicket {

  UUID productId();

  UUID applicationId();

  UUID originalRecordEntryId();

  UUID newRecordEntryId();

  ZonedDateTime publishedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime requestClosedAt();

  Boolean includeUndeliveredRecipients();

  Boolean dryRun();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(originalRecordEntryId().toString())
        .add("resend")
        .add(newRecordEntryId().toString())
        .toString();
  }
}
