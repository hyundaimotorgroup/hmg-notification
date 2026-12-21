package com.hmg.notification.base.common.ticket.ticket.email;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String email,
    String name,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordTicket, TemplateSendRequest, EmailReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.EMAIL_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public EmailRecordStep1DLQTicket toStep1DLQTicket() {
    return new EmailRecordStep1DLQTicket(
        productId,
        applicationId,
        recordEntryId,
        collectorId,
        recordSequence,
        email,
        name,
        parameters,
        requestedAt,
        0L);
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
