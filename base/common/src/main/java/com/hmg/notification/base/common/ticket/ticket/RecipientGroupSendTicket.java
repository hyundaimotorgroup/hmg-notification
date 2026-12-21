package com.hmg.notification.base.common.ticket.ticket;

import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecipientGroupSendTicket extends RetryableSendTicket {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  UUID templateId();

  UUID groupId();

  ZonedDateTime publishedAt();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("recipient-group-send")
        .toString();
  }
}
