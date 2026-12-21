package com.hmg.notification.base.common.ticket.ticket;

import com.hmg.notification.base.common.ticket.ScheduleTicket;
import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordEntryScheduleTicket extends ScheduleTicket {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  String templateId(); //TODO : change the templateId to UUID

  ZonedDateTime scheduledAt();

  Long retryCount();

  @Override
  default String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("schedule")
        .toString();
  }
}
