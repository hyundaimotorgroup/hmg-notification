package com.hmg.notification.base.common.ticket.ticket;

import java.util.StringJoiner;
import java.util.UUID;

public interface RecordTicket extends SendTicket {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long collectorId();

  Long recordSequence();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(recordEntryId().toString())
        .add(collectorId().toString())
        .add(recordSequence().toString())
        .toString();
  }
}
