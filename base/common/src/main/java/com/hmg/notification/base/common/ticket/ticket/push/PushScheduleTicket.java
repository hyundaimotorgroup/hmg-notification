package com.hmg.notification.base.common.ticket.ticket.push;

import com.hmg.notification.base.common.ticket.ScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record PushScheduleTicket(
    int recordId,
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    UUID deviceId,
    String alias,
    ZonedDateTime requestedAt,
    ZonedDateTime createdAt,
    ZonedDateTime scheduledAt,
    @With Long retryCount
) implements ScheduleTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_SCHEDULE;

  @Override
  public String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(entryId().toString())
        .add("schedule")
        .add(Integer.toString(recordId))
        .toString();
  }

  @Override
  public String getTopic(DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public PushScheduleTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
