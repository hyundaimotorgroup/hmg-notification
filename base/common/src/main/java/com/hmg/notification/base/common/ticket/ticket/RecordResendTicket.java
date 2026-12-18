package com.hmg.notification.base.common.ticket.ticket;

import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordResendTicket extends ResendTicket {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long collectorId();

  Long recordSequence();

  ZonedDateTime submitClosedAt();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(recordEntryId().toString())
        .add(collectorId().toString())
        .add(recordSequence().toString())
        .toString();
  }
}
