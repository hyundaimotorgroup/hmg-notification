package com.hmg.notification.base.domain.send.email;

import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryScheduleTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailScheduleEvent(
    UUID recordEntryId,
    UUID productId,
    UUID applicationId,
    String templateId,
    ZonedDateTime scheduledAt
) implements ScheduleEvent {

  @Override
  public RecordEntryScheduleTicket toRecordEntryScheduleTicket() {
    return EmailRecordEntryScheduleTicket.builder()
        .recordEntryId(recordEntryId)
        .productId(productId)
        .applicationId(applicationId)
        .templateId(templateId)
        .scheduledAt(scheduledAt)
        .build();
  }
}
