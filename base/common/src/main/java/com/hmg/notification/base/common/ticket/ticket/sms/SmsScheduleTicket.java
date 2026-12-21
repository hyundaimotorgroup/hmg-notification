package com.hmg.notification.base.common.ticket.ticket.sms;

import com.hmg.notification.base.common.ticket.ScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record SmsScheduleTicket(
    int recordId,
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    int recordNumber,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    ZonedDateTime requestedAt,
    ZonedDateTime createdAt,
    ZonedDateTime scheduledAt,
    @With Long retryCount) implements ScheduleTicket, SmsReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.SMS_SCHEDULE;

  @Override
  public String getKey() {
    return new StringJoiner(":")
        .add(productId().toString())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("schedule")
        .add(Integer.toString(recordId))
        .toString();
  }

  @Override
  public String getTopic(final DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public SmsScheduleTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}

