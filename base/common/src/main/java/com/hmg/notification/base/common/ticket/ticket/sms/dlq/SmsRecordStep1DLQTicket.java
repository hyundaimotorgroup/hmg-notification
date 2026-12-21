package com.hmg.notification.base.common.ticket.ticket.sms.dlq;

import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsReceiver;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder
public record SmsRecordStep1DLQTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    Map<String, String> parameters,
    ZonedDateTime requestedAt,
    @With Long retryCount) implements RecordDLQTicket, TemplateSendRequest, SmsReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.SMS_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getStep1DLQTopic();
  }

  public SmsRecordStep1DLQTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 0L);
  }

  public <ENTITY> SmsRecordStep2DLQTicket<ENTITY> toStep2DLQTicket(ENTITY entity) {
    return new SmsRecordStep2DLQTicket<>(
        productId(),
        applicationId(),
        recordEntryId(),
        billingKey(),
        collectorId(),
        recordSequence(),
        entity,
        0L);
  }
}
