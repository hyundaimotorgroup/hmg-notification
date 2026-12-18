package com.hmg.notification.base.common.ticket.ticket.email.dlq;

import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailReceiver;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record EmailRecordStep1DLQTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String email,
    String name,
    Map<String, String> parameters,
    ZonedDateTime requestedAt,
    @With Long retryCount) implements RecordDLQTicket, TemplateSendRequest, EmailReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.EMAIL_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep1DLQTopic();
  }

  public EmailRecordStep1DLQTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }

  public <ENTITY> EmailRecordStep2DLQTicket<ENTITY> toStep2DLQTicket(ENTITY entity) {
    return new EmailRecordStep2DLQTicket<>(
        productId(),
        applicationId(),
        recordEntryId(),
        collectorId(),
        recordSequence(),
        entity,
        0L);
  }
}
