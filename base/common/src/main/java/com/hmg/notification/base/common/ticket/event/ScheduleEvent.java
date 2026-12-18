package com.hmg.notification.base.common.ticket.event;

import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface ScheduleEvent {

  UUID recordEntryId();

  UUID productId();

  UUID applicationId();

  String templateId();

  ZonedDateTime scheduledAt();

  RecordEntryScheduleTicket toRecordEntryScheduleTicket();
}
