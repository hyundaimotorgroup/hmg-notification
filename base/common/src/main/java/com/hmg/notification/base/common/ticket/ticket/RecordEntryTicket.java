package com.hmg.notification.base.common.ticket.ticket;

import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordEntryTicket extends SendTicket {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  UUID templateId();

  ZonedDateTime publishedAt();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  // TODO: original record id must be implemented when developing resend logic
  default UUID originalRecordId() {
    return null;
  }

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .toString();
  }
}
